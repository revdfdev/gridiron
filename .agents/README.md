# .agents

Project knowledge for agents. Project facts live in AGENTS.md; stack patterns in agent-config's rules.

- `memory.md` — decisions and traps the code can't show. Dated, newest first, about 15 lines.
  When one changes, replace the line; git keeps the old one.
- `architecture/` — how the system fits together: components, data flow, contracts. Updated when
  a register closes, not during work.
- `product/` — what the product is and where it is going.
- `trackers/` — registers for work in progress (register-mode skill). Finished ones move to
  `trackers/completed/`.
- `handoffs/` — only when stopping mid-work without a register.
