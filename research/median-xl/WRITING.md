# Writing brief: "Median XL Σ 2.14 — Cẩm nang build nhân vật" (Vietnamese)

Output: one HTML fragment per chapter in
/private/tmp/claude-501/-Users-son-skylab-books/ad90ea02-5b78-414a-afb7-2a12dbbfbd96/scratchpad/mxl/book/NNN.html
(NNN = the chapter number you are assigned, zero-padded). No <html>/<head>/<body>.

## Sources — the ONLY facts you may use (all in scratchpad/mxl/)
- guides.md — notes from the official forum guides (each with version/date) + official docs mercenary page. Read in the user's browser on 2026-12-18.
- repo-systems.md — game data & patch notes 2.14.0–2.14.6 from GitHub azadix/medianxl-db (2.14 export).
- builds-a.md — Amazon/Assassin/Barbarian/Druid skill trees (2.14 data) + 2.14.0 balance changes.
- classes.md and trees-b.md — skill trees for all 7 classes incl. Necromancer/Paladin/Sorceress, shared Mastery/Reward/Innate trees.
Never fill gaps from memory. If a fact isn't in these files, leave it out or say plainly "nguồn không nói rõ". Numbers, skill/item/quest names must match the notes exactly. When two sources disagree, prefer: patch notes 2.14.x > docs > 2.14 guide > older guide, and mention the conflict briefly.

## Language & style
- Vietnamese, plain and practical, addressing the reader as "bạn". Explain like a friend who plays the mod: what to do, in what order, why. No hype, no filler, no emoji.
- Keep all in-game names in English exactly as in the game (skills, items, runewords, quests, areas, stats). On first use in a chapter, gloss jargon in Vietnamese once, e.g. "Tiered Unique (TU — đồ unique có 4 bậc, nâng bậc bằng Arcane Crystal)". Common abbreviations (TU, SU, SSU, MO, AC, MF, FHR, IAS, XSF/SSF) explained once in their chapter.
- Each build section must name its source: "Theo hướng dẫn «XSF Spearzon» của Wulf trên diễn đàn Median XL (bản 2.14)". Older-version sources must be flagged ("viết cho bản 2.x cũ, có thể đã thay đổi").
- Chapter length: aim 2,500–6,000 words; hard max ~8,000.

## HTML rules (the app inserts this raw — keep it clean)
- Exactly one <h2> at the top = chapter title. Sections <h3>, sub-sections <h4> only if needed.
- Allowed tags: h2 h3 h4 p ul ol li strong em blockquote br code small. NO tables (the app has no table CSS — use lists), no images, no <a>, no script/style/iframe/link, no attributes at all (no class/style/id/href).
- URLs, if needed, as plain text inside <code>, e.g. <code>docs.median-xl.com/doc/items/cube</code>.
- Use <ul>/<ol> for gear progressions and skill-point orders; <strong> for skill/item names in progression lists is fine; <blockquote> for important warnings/tips.
- Escape & < > in text.

## Done check (do it before reporting)
- Grep your files: no '<table', '<a ', 'href', 'style=', 'class=', '<img', '<script'.
- Every number/name you wrote appears in the source notes.
- Final message: list of files written, word count each, and a short list of things you left out because the sources didn't cover them.
