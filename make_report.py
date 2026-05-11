import re
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

REPORT_MD = "/home/user/testAnimeSurvivor/Report.md"
OUTPUT_DOCX = "/home/user/testAnimeSurvivor/Report.docx"

FONT_NAME = "TH Sarabun New"
FONT_SIZE = 14
CODE_FONT = "Courier New"
CODE_SIZE = 10

IMAGE_TRIGGERS = ["uml", "diagram", "ภาพ", "screenshot", "รูป"]
INLINE_RE = re.compile(r"(\*\*[^*\n]+\*\*|\*[^*\n]+\*|`[^`\n]+`|\[[^\]]+\]\([^\)]*\))")


# ── Font helpers ────────────────────────────────────────────────────────────

def _set_rfonts(rPr, name):
    rFonts = rPr.find(qn("w:rFonts"))
    if rFonts is None:
        rFonts = OxmlElement("w:rFonts")
        rPr.insert(0, rFonts)
    for attr in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
        rFonts.set(qn(attr), name)


def apply_font(run, bold=False, italic=False, size=FONT_SIZE, code=False):
    if code:
        run.font.name = CODE_FONT
        run.font.size = Pt(CODE_SIZE)
        run.font.color.rgb = RGBColor(0xC7, 0x25, 0x4E)
        return
    run.font.name = FONT_NAME
    run.font.size = Pt(size)
    run.bold = bold
    run.italic = italic
    _set_rfonts(run._r.get_or_add_rPr(), FONT_NAME)


def configure_styles(doc):
    mapping = {
        "Normal":      (FONT_SIZE, False, False),
        "Heading 1":   (22, True,  False),
        "Heading 2":   (18, True,  False),
        "Heading 3":   (16, True,  False),
        "List Bullet": (FONT_SIZE, False, False),
        "List Number": (FONT_SIZE, False, False),
    }
    for style_name, (sz, bold, italic) in mapping.items():
        try:
            st = doc.styles[style_name]
            st.font.name = FONT_NAME
            st.font.size = Pt(sz)
            st.font.bold = bold
            _set_rfonts(st.element.get_or_add_rPr(), FONT_NAME)
        except KeyError:
            pass


# ── Inline formatting ───────────────────────────────────────────────────────

def add_inline_runs(para, text, default_size=FONT_SIZE, bold=False, italic=False):
    """Add runs to para, respecting **bold**, *italic*, `code`, [link](url)."""
    parts = INLINE_RE.split(text)
    for part in parts:
        if not part:
            continue
        # markdown link → text only
        lm = re.match(r"\[([^\]]+)\]\([^\)]*\)", part)
        if lm:
            run = para.add_run(lm.group(1))
            apply_font(run, bold=bold, italic=italic, size=default_size)
        elif part.startswith("**") and part.endswith("**") and len(part) > 4:
            run = para.add_run(part[2:-2])
            apply_font(run, bold=True, italic=italic, size=default_size)
        elif part.startswith("*") and part.endswith("*") and len(part) > 2:
            run = para.add_run(part[1:-1])
            apply_font(run, bold=bold, italic=True, size=default_size)
        elif part.startswith("`") and part.endswith("`") and len(part) > 2:
            run = para.add_run(part[1:-1])
            apply_font(run, code=True)
        else:
            run = para.add_run(part)
            apply_font(run, bold=bold, italic=italic, size=default_size)


def plain(text):
    """Strip all markdown markers to plain text."""
    text = re.sub(r"\*\*([^*]+)\*\*", r"\1", text)
    text = re.sub(r"\*([^*]+)\*",     r"\1", text)
    text = re.sub(r"`([^`]+)`",       r"\1", text)
    text = re.sub(r"\[([^\]]+)\]\([^\)]*\)", r"\1", text)
    return text


# ── Document helpers ────────────────────────────────────────────────────────

def set_margins(doc, cm=2.5):
    for s in doc.sections:
        s.top_margin = s.bottom_margin = s.left_margin = s.right_margin = Cm(cm)


def add_toc(doc):
    """Insert a Word TOC field (auto-generates clickable links when updated in Word)."""
    h = doc.add_heading("สารบัญ", level=1)
    for run in h.runs:
        apply_font(run, bold=True, size=22)

    para = doc.add_paragraph()
    run = para.add_run()
    # begin field
    fc_begin = OxmlElement("w:fldChar")
    fc_begin.set(qn("w:fldCharType"), "begin")
    run._r.append(fc_begin)
    # instruction
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = ' TOC \\o "1-3" \\h \\z \\u '
    run._r.append(instr)
    # separate
    fc_sep = OxmlElement("w:fldChar")
    fc_sep.set(qn("w:fldCharType"), "separate")
    run._r.append(fc_sep)
    # placeholder text
    fld_run = OxmlElement("w:r")
    t = OxmlElement("w:t")
    t.text = "(กด Ctrl+A แล้ว F9 ใน Word เพื่ออัพเดทสารบัญ)"
    fld_run.append(t)
    run._r.append(fld_run)
    # end
    fc_end = OxmlElement("w:fldChar")
    fc_end.set(qn("w:fldCharType"), "end")
    run._r.append(fc_end)

    doc.add_paragraph()


def add_title_page(doc):
    doc.add_paragraph()
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run("Test Anime Survivor")
    run.font.name = FONT_NAME
    run.font.size = Pt(40)
    run.bold = True
    run.font.color.rgb = RGBColor(0x1F, 0x49, 0x7D)
    _set_rfonts(run._r.get_or_add_rPr(), FONT_NAME)

    p2 = doc.add_paragraph()
    p2.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r2 = p2.add_run("Project Report — CP Project 2025-2")
    apply_font(r2, size=18, italic=True)

    p3 = doc.add_paragraph()
    p3.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r3 = p3.add_run("Programming Methodology  |  Java + JavaFX")
    apply_font(r3, size=14)

    for _ in range(6):
        doc.add_paragraph()
    doc.add_page_break()


def add_image_placeholder(doc):
    tbl = doc.add_table(rows=1, cols=1)
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    # fixed width 14 cm
    tblPr = tbl._tbl.tblPr
    tblW = tblPr.find(qn("w:tblW"))
    if tblW is None:
        tblW = OxmlElement("w:tblW")
        tblPr.append(tblW)
    tblW.set(qn("w:w"), str(int(Cm(14).twips // 20 * 20)))
    tblW.set(qn("w:type"), "dxa")

    cell = tbl.cell(0, 0)
    p = cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run("[ แทรกรูปภาพที่นี่ ]")
    apply_font(run, italic=True, size=13)
    run.font.color.rgb = RGBColor(0x88, 0x88, 0x88)

    # row height ~7 cm
    tr = tbl.rows[0]._tr
    trPr = tr.get_or_add_trPr()
    trH = OxmlElement("w:trHeight")
    trH.set(qn("w:val"), str(int(Cm(7).twips // 20 * 20)))
    trH.set(qn("w:hRule"), "exact")
    trPr.append(trH)
    doc.add_paragraph()


def add_code_block(doc, lines):
    for line in lines:
        p = doc.add_paragraph()
        p.paragraph_format.left_indent = Cm(1)
        run = p.add_run(line if line.strip() else " ")
        run.font.name = CODE_FONT
        run.font.size = Pt(CODE_SIZE)
        pPr = p._p.get_or_add_pPr()
        shd = OxmlElement("w:shd")
        shd.set(qn("w:val"), "clear")
        shd.set(qn("w:color"), "auto")
        shd.set(qn("w:fill"), "F2F2F2")
        pPr.append(shd)


def add_table(doc, table_lines):
    rows = []
    for line in table_lines:
        if re.match(r"^\|[-| :]+\|$", line.strip()):
            continue
        cols = [c.strip() for c in line.strip("|").split("|")]
        rows.append(cols)
    if not rows:
        return

    max_cols = max(len(r) for r in rows)
    tbl = doc.add_table(rows=len(rows), cols=max_cols)
    tbl.style = "Table Grid"
    tbl.alignment = WD_TABLE_ALIGNMENT.LEFT
    tbl.autofit = True

    # width = auto (fit content)
    tblPr = tbl._tbl.tblPr
    tblW = tblPr.find(qn("w:tblW"))
    if tblW is None:
        tblW = OxmlElement("w:tblW")
        tblPr.append(tblW)
    tblW.set(qn("w:w"), "0")
    tblW.set(qn("w:type"), "auto")

    for r_idx, row in enumerate(rows):
        for c_idx in range(max_cols):
            cell_text = row[c_idx] if c_idx < len(row) else ""
            cell = tbl.cell(r_idx, c_idx)
            p = cell.paragraphs[0]
            p.clear()
            add_inline_runs(p, cell_text, bold=(r_idx == 0))

    doc.add_paragraph()


def should_add_placeholder(text):
    return any(t in text.lower() for t in IMAGE_TRIGGERS)


# ── Main build ──────────────────────────────────────────────────────────────

def build_docx():
    doc = Document()
    set_margins(doc)
    configure_styles(doc)
    add_title_page(doc)
    add_toc(doc)
    doc.add_page_break()

    with open(REPORT_MD, encoding="utf-8") as f:
        lines = [l.rstrip("\n") for l in f.readlines()]

    in_code = False
    code_lines = []
    table_lines = []
    skip_toc_list = False   # skip the markdown TOC list items

    for line in lines:
        # ── code fence ──
        if line.strip().startswith("```"):
            if not in_code:
                in_code = True
                code_lines = []
            else:
                add_code_block(doc, code_lines)
                in_code = False
                code_lines = []
            continue

        if in_code:
            code_lines.append(line)
            continue

        # ── flush table ──
        if not line.strip().startswith("|") and table_lines:
            add_table(doc, table_lines)
            table_lines = []

        # ── table row ──
        if line.strip().startswith("|"):
            table_lines.append(line)
            continue

        # ── headings ──
        m = re.match(r"^(#{1,6})\s+(.*)", line)
        if m:
            level = min(len(m.group(1)), 3)
            text = plain(m.group(2))

            # Skip the markdown สารบัญ heading (replaced by Word TOC)
            if text.strip() == "สารบัญ":
                skip_toc_list = True
                continue

            skip_toc_list = False
            doc.add_heading(text, level=level)
            if should_add_placeholder(text):
                doc.add_paragraph()
                add_image_placeholder(doc)
            continue

        # ── skip markdown TOC list items ──
        if skip_toc_list:
            if re.match(r"^\d+\.\s+\[", line) or line.strip() == "" or line.strip() == "---":
                if line.strip() == "---":
                    skip_toc_list = False
                continue
            else:
                skip_toc_list = False

        # ── horizontal rule ──
        if re.match(r"^---+$", line.strip()):
            continue

        # ── bullet ──
        m = re.match(r"^(\s*)[-*]\s+(.*)", line)
        if m:
            p = doc.add_paragraph(style="List Bullet")
            add_inline_runs(p, m.group(2))
            continue

        # ── numbered list ──
        m = re.match(r"^\d+\.\s+(.*)", line)
        if m:
            p = doc.add_paragraph(style="List Number")
            add_inline_runs(p, m.group(1))
            continue

        # ── blank line ──
        if line.strip() == "":
            continue

        # ── normal paragraph ──
        p = doc.add_paragraph()
        add_inline_runs(p, line)

    if table_lines:
        add_table(doc, table_lines)

    doc.save(OUTPUT_DOCX)
    print(f"Saved: {OUTPUT_DOCX}")


if __name__ == "__main__":
    build_docx()
