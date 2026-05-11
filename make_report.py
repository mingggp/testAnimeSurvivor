import re
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_ALIGN_VERTICAL
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

REPORT_MD = "/home/user/testAnimeSurvivor/Report.md"
OUTPUT_DOCX = "/home/user/testAnimeSurvivor/Report.docx"

IMAGE_PLACEHOLDER_TRIGGERS = ["uml", "diagram", "ภาพ", "screenshot", "รูป"]


def set_margins(doc, cm_val=2.5):
    for section in doc.sections:
        section.top_margin = Cm(cm_val)
        section.bottom_margin = Cm(cm_val)
        section.left_margin = Cm(cm_val)
        section.right_margin = Cm(cm_val)


def add_page_break(doc):
    doc.add_page_break()


def add_title_page(doc):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run("Test Anime Survivor")
    run.bold = True
    run.font.size = Pt(36)
    run.font.color.rgb = RGBColor(0x1F, 0x49, 0x7D)

    p2 = doc.add_paragraph()
    p2.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run2 = p2.add_run("Project Report — CP Project 2025-2")
    run2.font.size = Pt(16)
    run2.font.color.rgb = RGBColor(0x40, 0x40, 0x40)

    for _ in range(4):
        doc.add_paragraph()

    add_page_break(doc)


def add_image_placeholder(doc):
    table = doc.add_table(rows=1, cols=1)
    table.style = "Table Grid"
    cell = table.rows[0].cells[0]
    cell.width = Cm(14)
    cell.height = Cm(8)
    p = cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run("[ แทรกรูปภาพที่นี่ ]")
    run.font.size = Pt(14)
    run.font.color.rgb = RGBColor(0x88, 0x88, 0x88)
    run.italic = True
    # set row height
    tr = table.rows[0]._tr
    trPr = tr.get_or_add_trPr()
    trHeight = OxmlElement("w:trHeight")
    trHeight.set(qn("w:val"), str(int(Cm(8).twips)))
    trHeight.set(qn("w:hRule"), "exact")
    trPr.append(trHeight)
    doc.add_paragraph()


def add_code_block(doc, lines):
    for line in lines:
        p = doc.add_paragraph()
        p.paragraph_format.left_indent = Cm(1)
        run = p.add_run(line if line else " ")
        run.font.name = "Courier New"
        run.font.size = Pt(9)
        # light gray shading
        pPr = p._p.get_or_add_pPr()
        shd = OxmlElement("w:shd")
        shd.set(qn("w:val"), "clear")
        shd.set(qn("w:color"), "auto")
        shd.set(qn("w:fill"), "F2F2F2")
        pPr.append(shd)


def parse_inline(text):
    """Strip markdown bold/italic/code markers, return plain text."""
    text = re.sub(r"\*\*(.+?)\*\*", r"\1", text)
    text = re.sub(r"\*(.+?)\*", r"\1", text)
    text = re.sub(r"`(.+?)`", r"\1", text)
    text = re.sub(r"\[([^\]]+)\]\([^\)]+\)", r"\1", text)
    return text


def parse_table(doc, table_lines):
    rows = []
    for line in table_lines:
        line = line.strip()
        if re.match(r"^\|[-| :]+\|$", line):
            continue
        cols = [c.strip() for c in line.strip("|").split("|")]
        rows.append(cols)

    if not rows:
        return

    max_cols = max(len(r) for r in rows)
    table = doc.add_table(rows=len(rows), cols=max_cols)
    table.style = "Table Grid"

    for r_idx, row in enumerate(rows):
        for c_idx, cell_text in enumerate(row):
            if c_idx >= max_cols:
                break
            cell = table.cell(r_idx, c_idx)
            cell.text = parse_inline(cell_text)
            if r_idx == 0:
                for run in cell.paragraphs[0].runs:
                    run.bold = True

    doc.add_paragraph()


def should_add_placeholder(heading_text):
    lower = heading_text.lower()
    return any(trigger in lower for trigger in IMAGE_PLACEHOLDER_TRIGGERS)


def build_docx():
    doc = Document()
    set_margins(doc)
    add_title_page(doc)

    with open(REPORT_MD, encoding="utf-8") as f:
        lines = f.readlines()

    i = 0
    in_code = False
    code_lines = []
    table_lines = []
    in_table = False

    while i < len(lines):
        line = lines[i].rstrip("\n")

        # --- code block ---
        if line.strip().startswith("```"):
            if not in_code:
                in_code = True
                code_lines = []
            else:
                add_code_block(doc, code_lines)
                in_code = False
                code_lines = []
            i += 1
            continue

        if in_code:
            code_lines.append(line)
            i += 1
            continue

        # --- table ---
        if line.strip().startswith("|"):
            table_lines.append(line)
            i += 1
            continue
        elif table_lines:
            parse_table(doc, table_lines)
            table_lines = []

        # --- headings ---
        m = re.match(r"^(#{1,3})\s+(.*)", line)
        if m:
            level = len(m.group(1))
            text = parse_inline(m.group(2))
            style = f"Heading {level}"
            p = doc.add_heading(text, level=level)
            if should_add_placeholder(text):
                doc.add_paragraph()
                add_image_placeholder(doc)
            i += 1
            continue

        # --- horizontal rule ---
        if re.match(r"^---+$", line.strip()):
            p = doc.add_paragraph()
            p.paragraph_format.space_after = Pt(6)
            i += 1
            continue

        # --- bullets ---
        m = re.match(r"^(\s*)[-*]\s+(.*)", line)
        if m:
            text = parse_inline(m.group(2))
            p = doc.add_paragraph(text, style="List Bullet")
            i += 1
            continue

        # --- numbered list ---
        m = re.match(r"^\d+\.\s+(.*)", line)
        if m:
            text = parse_inline(m.group(1))
            p = doc.add_paragraph(text, style="List Number")
            i += 1
            continue

        # --- blank line ---
        if line.strip() == "":
            i += 1
            continue

        # --- normal paragraph ---
        text = parse_inline(line)
        doc.add_paragraph(text)
        i += 1

    # flush remaining table
    if table_lines:
        parse_table(doc, table_lines)

    doc.save(OUTPUT_DOCX)
    print(f"Saved: {OUTPUT_DOCX}")


if __name__ == "__main__":
    build_docx()
