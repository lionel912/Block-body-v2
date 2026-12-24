# BlockBody 0.3.1 (Minecraft 1.21.1, NeoForge)

Hancurkan atau pungut blok kubus penuh untuk mengisi bagian tubuh. Bagian tubuh yang terisi akan dirender sebagai blok.

## Bonus Max Health

Bonus dihitung per bagian tubuh yang terisi, dan tier blok menentukan nilai bonus tiap bagian:

- Blok biasa (Tier 1): +1 poin darah per bagian
- Tier 2: +2 poin darah per bagian
- Tier 3: +3 poin darah per bagian
- Tier 4: +4 poin darah per bagian
- Air/kosong: +0 poin darah

Contoh: kepala berisi batu biasa (+1), badan berisi blok besi (+2), dan satu lengan berisi blok berlian (+3) menghasilkan bonus +6 poin darah (+3 hati). Makin banyak bagian terisi, makin besar bonus; makin tinggi tier bloknya, makin besar bonus per bagian. Nilai dapat diubah di konfigurasi server.

Perintah:

- `/blockbody status` — lihat jumlah bagian terisi dan bonus Max Health
- `/blockbody reset` — kosongkan semua bagian tubuh
- `/blockbody reset <head|body|right_arm|left_arm|right_leg|left_leg>` — kosongkan satu bagian
- `/blockbody set <bagian> <blok>` — pasang blok tertentu (perlu cheat/op)

Konfigurasi: `saves/<dunia>/serverconfig/blockbody-server.toml`
Tag tier blok: `data/blockbody/tags/block/` (dapat ditimpa datapack).

Jalankan `/blockbody reset` sebelum mencopot mod agar bonus darah ikut hilang.
