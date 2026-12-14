import { cpSync, mkdirSync, rmSync, writeFileSync } from 'node:fs';

const apiUrl = (process.env.TXAPITA_API_URL || 'http://localhost:8080')
    .replace(/\/+$/, '');

rmSync(new URL('./dist/', import.meta.url), { recursive: true, force: true });
mkdirSync(new URL('./dist/', import.meta.url), { recursive: true });
cpSync(new URL('./src/', import.meta.url), new URL('./dist/', import.meta.url), {
    recursive: true,
});
writeFileSync(
    new URL('./dist/config.js', import.meta.url),
    `window.TXAPITA_API_URL = ${JSON.stringify(apiUrl)};\n`
);
