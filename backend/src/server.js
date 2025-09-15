import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import db from './db.js';
import path from 'path';
import { fileURLToPath } from 'url';

dotenv.config();

const app = express();
app.use(cors());
app.use(express.json({ limit: '100kb' }));

// Basic security headers
app.use((req, res, next) => {
	res.setHeader('X-Content-Type-Options', 'nosniff');
	res.setHeader('X-Frame-Options', 'DENY');
	res.setHeader('Referrer-Policy', 'no-referrer');
	res.setHeader('X-XSS-Protection', '0');
	next();
});

// Simple in-memory rate limiter per IP
const RATE_WINDOW_MS = 15 * 60 * 1000;
const RATE_LIMIT = 300; // requests per window per IP
const ipHits = new Map();
app.use((req, res, next) => {
	const now = Date.now();
	const ip = req.ip || req.headers['x-forwarded-for'] || req.connection.remoteAddress || 'unknown';
	let entry = ipHits.get(ip);
	if (!entry || now - entry.start > RATE_WINDOW_MS) {
		entry = { start: now, count: 0 };
		ipHits.set(ip, entry);
	}
	entry.count += 1;
	if (entry.count > RATE_LIMIT) {
		return res.status(429).json({ error: 'Too many requests' });
	}
	next();
});

const PORT = process.env.PORT || 4000;

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const webDir = path.resolve(__dirname, '..', '..', 'web');

// Validation helpers
const MAX_TITLE = 100;
const MAX_DESCRIPTION = 1000;
function normalizeTitle(title) {
	return String(title || '').trim();
}
function isDuplicateTitle(title) {
	const t = title.toLowerCase();
	const row = db.prepare('SELECT 1 FROM features WHERE lower(title) = ? LIMIT 1').get(t);
	return !!row;
}

// Async handler wrapper
function asyncHandler(fn) {
	return (req, res, next) => {
		Promise.resolve(fn(req, res, next)).catch(next);
	};
}

// Health
app.get('/api/health', (req, res) => {
	res.json({ ok: true });
});

// List features
app.get('/api/features', (req, res) => {
	const features = db.prepare('SELECT id, title, description, votes, created_at FROM features ORDER BY votes DESC, created_at DESC').all();
	res.json({ features });
});

// Create feature
app.post('/api/features', asyncHandler(async (req, res) => {
	const rawTitle = req.body?.title;
	const description = typeof req.body?.description === 'string' ? req.body.description : null;
	const title = normalizeTitle(rawTitle);
	if (!title) {
		return res.status(400).json({ error: 'Title is required' });
	}
	if (title.length > MAX_TITLE) {
		return res.status(400).json({ error: `Title too long (max ${MAX_TITLE})` });
	}
	if (description && description.length > MAX_DESCRIPTION) {
		return res.status(400).json({ error: `Description too long (max ${MAX_DESCRIPTION})` });
	}
	if (isDuplicateTitle(title)) {
		return res.status(409).json({ error: 'A feature with this title already exists' });
	}
	const stmt = db.prepare('INSERT INTO features (title, description) VALUES (?, ?)');
	const info = stmt.run(title, description || null);
	const created = db.prepare('SELECT id, title, description, votes, created_at FROM features WHERE id = ?').get(info.lastInsertRowid);
	res.status(201).json({ feature: created });
}));

// Upvote
app.post('/api/features/:id/upvote', asyncHandler(async (req, res) => {
	const id = Number(req.params.id);
	if (!Number.isInteger(id) || id <= 0) {
		return res.status(400).json({ error: 'Invalid id' });
	}
	const exists = db.prepare('SELECT id FROM features WHERE id = ?').get(id);
	if (!exists) return res.status(404).json({ error: 'Feature not found' });
	const upd = db.prepare('UPDATE features SET votes = votes + 1 WHERE id = ?');
	upd.run(id);
	const updated = db.prepare('SELECT id, title, description, votes, created_at FROM features WHERE id = ?').get(id);
	res.json({ feature: updated });
}));

// Serve static web client
app.use(express.static(webDir));
app.get('/', (req, res) => {
	res.sendFile(path.join(webDir, 'index.html'));
});

// Centralized error handler
// eslint-disable-next-line no-unused-vars
app.use((err, req, res, next) => {
	console.error('Unhandled error:', err);
	if (res.headersSent) return;
	res.status(500).json({ error: 'Internal Server Error' });
});

app.listen(PORT, () => {
	console.log(`Feature Voting API listening on http://localhost:${PORT}`);
});
