import Database from 'better-sqlite3';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const dataDir = path.join(__dirname, '..', 'data');
if (!fs.existsSync(dataDir)) {
	fs.mkdirSync(dataDir, { recursive: true });
}

const dbPath = path.join(dataDir, 'app.db');
const db = new Database(dbPath);

db.pragma('journal_mode = WAL');

db.exec(`
CREATE TABLE IF NOT EXISTS features (
	id INTEGER PRIMARY KEY AUTOINCREMENT,
	title TEXT NOT NULL,
	description TEXT,
	votes INTEGER NOT NULL DEFAULT 0,
	created_at TEXT NOT NULL DEFAULT (datetime('now'))
);
`);

// Seed if empty
const row = db.prepare('SELECT COUNT(1) as count FROM features').get();
if (row.count === 0) {
	const seed = db.prepare('INSERT INTO features (title, description, votes) VALUES (?, ?, ?)');
	const features = [
		['Dark Mode', 'Allow users to switch to a dark theme', 3],
		['Offline Support', 'Use the app without internet connection', 2],
		['Export to CSV', 'Export lists and reports to CSV', 1]
	];
	const tx = db.transaction((items) => {
		for (const item of items) seed.run(item[0], item[1], item[2]);
	});
	tx(features);
}

export default db;
