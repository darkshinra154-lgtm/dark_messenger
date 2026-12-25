/**
 * Secure server-side proxy for Gemini API (Unit 19).
 * Reads GEMINI_API_KEY exclusively from server/.env so no API key is ever bundled in the Android APK.
 */

const GEMINI_MODEL = process.env.GEMINI_MODEL || 'gemini-2.5-flash';

function isGeminiConfigured() {
  return Boolean(process.env.GEMINI_API_KEY && process.env.GEMINI_API_KEY.trim().length > 0);
}

async function callGemini(prompt, systemInstruction = 'You are Digital Chat AI Assistant. Be helpful, concise, and reply in the same language as the user.') {
  if (!isGeminiConfigured()) {
    return {
      configured: false,
      error: 'GEMINI_API_KEY is not configured in server/.env. Add a free Gemini API key there to enable live AI responses.',
    };
  }

  const apiKey = process.env.GEMINI_API_KEY.trim();
  const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(GEMINI_MODEL)}:generateContent`;

  const response = await fetch(endpoint, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'x-goog-api-key': apiKey,
    },
    body: JSON.stringify({
      system_instruction: { parts: [{ text: systemInstruction }] },
      contents: [{ role: 'user', parts: [{ text: String(prompt).slice(0, 12000) }] }],
      generationConfig: {
        temperature: 0.7,
        maxOutputTokens: 1024,
      },
    }),
  });

  if (!response.ok) {
    const errText = await response.text().catch(() => '');
    return {
      configured: true,
      error: `Gemini API returned HTTP ${response.status}`,
      details: errText.slice(0, 300),
    };
  }

  const data = await response.json();
  const text =
    data?.candidates?.[0]?.content?.parts?.map((p) => p.text || '').join('').trim() || '';
  return { configured: true, text };
}

function registerAiRoutes(app, requireAuth) {
  app.get('/api/ai/status', (_req, res) => {
    res.json({
      configured: isGeminiConfigured(),
      model: GEMINI_MODEL,
    });
  });

  app.post('/api/ai/chat', requireAuth, async (req, res) => {
    try {
      const prompt = String(req.body?.prompt || '').trim();
      const restricted = Boolean(req.body?.isRestrictedChat);
      if (restricted) {
        return res.status(403).json({ error: 'AI features are blocked in Restricted / Advanced Privacy chats.' });
      }
      if (!prompt) return res.status(400).json({ error: 'Prompt is required.' });
      const result = await callGemini(prompt);
      if (!result.configured) return res.status(503).json(result);
      if (result.error) return res.status(502).json(result);
      res.json({ reply: result.text, model: GEMINI_MODEL });
    } catch (err) {
      res.status(500).json({ error: err.message });
    }
  });

  app.post('/api/ai/summarize', requireAuth, async (req, res) => {
    try {
      const messages = Array.isArray(req.body?.messages) ? req.body.messages.slice(-50) : [];
      if (req.body?.isRestrictedChat) {
        return res.status(403).json({ error: 'Summaries are disabled in Restricted chats.' });
      }
      if (messages.length === 0) return res.status(400).json({ error: 'No messages to summarize.' });
      const joined = messages.map((m) => `${m.sender || 'User'}: ${String(m.text || '').slice(0, 300)}`).join('\n');
      const result = await callGemini(
        `Summarize these chat messages in 3 concise bullet points in the same language:\n\n${joined}`,
        'You summarize messaging threads clearly and concisely.'
      );
      if (!result.configured) return res.status(503).json(result);
      if (result.error) return res.status(502).json(result);
      res.json({ summary: result.text });
    } catch (err) {
      res.status(500).json({ error: err.message });
    }
  });

  app.post('/api/ai/translate', requireAuth, async (req, res) => {
    try {
      const text = String(req.body?.text || '').trim();
      const targetLang = String(req.body?.targetLanguage || 'English').slice(0, 40);
      if (!text) return res.status(400).json({ error: 'Text is required.' });
      const result = await callGemini(
        `Translate the following message into ${targetLang}. Return ONLY the translation:\n\n${text}`,
        'You are a precise translator for chat messages.'
      );
      if (!result.configured) return res.status(503).json(result);
      if (result.error) return res.status(502).json(result);
      res.json({ translation: result.text, targetLanguage: targetLang });
    } catch (err) {
      res.status(500).json({ error: err.message });
    }
  });

  app.post('/api/ai/replies', requireAuth, async (req, res) => {
    try {
      const lastMessage = String(req.body?.lastMessage || '').trim();
      if (!lastMessage) return res.status(400).json({ error: 'lastMessage is required.' });
      const result = await callGemini(
        `Suggest 3 very short, natural quick replies (max 6 words each, one per line, no numbering) in the same language to this message:\n\n"${lastMessage}"`,
        'Return exactly 3 short reply lines.'
      );
      if (!result.configured) return res.status(503).json(result);
      if (result.error) return res.status(502).json(result);
      const suggestions = result.text
        .split('\n')
        .map((l) => l.replace(/^[-*\d.)\s]+/, '').trim())
        .filter(Boolean)
        .slice(0, 3);
      res.json({ suggestions });
    } catch (err) {
      res.status(500).json({ error: err.message });
    }
  });

  app.post('/api/ai/rewrite', requireAuth, async (req, res) => {
    try {
      const text = String(req.body?.text || '').trim();
      const tone = String(req.body?.tone || 'professional').slice(0, 30);
      if (!text) return res.status(400).json({ error: 'Text is required.' });
      const result = await callGemini(
        `Rewrite this message in a ${tone} tone in the same language. Return ONLY the rewritten text:\n\n${text}`,
        'You help users polish chat messages.'
      );
      if (!result.configured) return res.status(503).json(result);
      if (result.error) return res.status(502).json(result);
      res.json({ rewritten: result.text });
    } catch (err) {
      res.status(500).json({ error: err.message });
    }
  });
}

module.exports = { registerAiRoutes, isGeminiConfigured };
