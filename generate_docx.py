import os
import re
import docx
from docx.shared import Pt, Inches, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import nsdecls, qn

def set_cell_background(cell, fill_hex):
    tcPr = cell._tc.get_or_add_tcPr()
    tcPr.append(parse_xml(f'<w:shd {nsdecls("w")} w:fill="{fill_hex}"/>'))

def set_cell_margins(cell, top=100, bottom=100, left=150, right=150):
    tcPr = cell._tc.get_or_add_tcPr()
    tcMar = parse_xml(f'<w:tcMar {nsdecls("w")}><w:top w:w="{top}" w:type="dxa"/><w:bottom w:w="{bottom}" w:type="dxa"/><w:left w:w="{left}" w:type="dxa"/><w:right w:w="{right}" w:type="dxa"/></w:tcMar>')
    tcPr.append(tcMar)

def set_table_borders(table, color="CCCCCC", sz="4", val="single"):
    tblPr = table._tbl.tblPr
    borders = parse_xml(
        f'<w:tblBorders {nsdecls("w")}>'
        f'<w:top w:val="{val}" w:sz="{sz}" w:space="0" w:color="{color}"/>'
        f'<w:bottom w:val="{val}" w:sz="{sz}" w:space="0" w:color="{color}"/>'
        f'<w:left w:val="none"/>'
        f'<w:right w:val="none"/>'
        f'<w:insideH w:val="{val}" w:sz="{sz}" w:space="0" w:color="{color}"/>'
        f'<w:insideV w:val="none"/>'
        f'</w:tblBorders>'
    )
    tblPr.append(borders)

def add_header_footer(doc):
    for s in doc.sections:
        s.top_margin = Inches(1.0)
        s.bottom_margin = Inches(1.0)
        s.left_margin = Inches(1.0)
        s.right_margin = Inches(1.0)

        # Header
        header = s.header
        hp = header.paragraphs[0]
        hp.alignment = WD_ALIGN_PARAGRAPH.RIGHT
        hrun = hp.add_run("SRS-TAHFIDZKU-V1.1 | Software Requirements Specification v1.1")
        hrun.font.name = "Calibri"
        hrun.font.size = Pt(8.5)
        hrun.font.color.rgb = RGBColor(120, 120, 120)

        # Footer
        footer = s.footer
        fp = footer.paragraphs[0]
        fp.alignment = WD_ALIGN_PARAGRAPH.LEFT
        frun1 = fp.add_run("Tahfidzku © 2026 — Program Studi Teknik Informatika UMY")
        frun1.font.name = "Calibri"
        frun1.font.size = Pt(8.5)
        frun1.font.color.rgb = RGBColor(120, 120, 120)

def add_styled_paragraph(doc, text, style='Normal', space_before=0, space_after=6, align=WD_ALIGN_PARAGRAPH.LEFT):
    p = doc.add_paragraph(style=style)
    p.alignment = align
    p.paragraph_format.space_before = Pt(space_before)
    p.paragraph_format.space_after = Pt(space_after)
    p.paragraph_format.line_spacing = 1.15
    append_formatted_text(p, text)
    return p

def append_formatted_text(paragraph, text, base_font_size=11, is_code=False):
    tokens = re.split(r'(\*\*.*?\*\*|\*.*?\*|`.*?`|\$\$.*?\$\$|\$.*?\$)', text)
    for token in tokens:
        if not token:
            continue
        if token.startswith('**') and token.endswith('**') and len(token) >= 4:
            run = paragraph.add_run(token[2:-2])
            run.font.bold = True
            run.font.name = "Calibri"
            run.font.size = Pt(base_font_size)
            run.font.color.rgb = RGBColor(30, 41, 59)
        elif token.startswith('*') and token.endswith('*') and len(token) >= 2 and not token.startswith('**'):
            run = paragraph.add_run(token[1:-1])
            run.font.italic = True
            run.font.name = "Calibri"
            run.font.size = Pt(base_font_size)
            run.font.color.rgb = RGBColor(50, 50, 50)
        elif token.startswith('`') and token.endswith('`') and len(token) >= 2:
            run = paragraph.add_run(token[1:-1])
            run.font.name = "Consolas"
            run.font.size = Pt(base_font_size - 1)
            run.font.color.rgb = RGBColor(194, 24, 91)
        elif token.startswith('$$') and token.endswith('$$'):
            run = paragraph.add_run(token[2:-2].strip())
            run.font.italic = True
            run.font.bold = True
            run.font.name = "Cambria Math"
            run.font.size = Pt(base_font_size)
            run.font.color.rgb = RGBColor(0, 108, 76)
        elif token.startswith('$') and token.endswith('$'):
            run = paragraph.add_run(token[1:-1].strip())
            run.font.italic = True
            run.font.name = "Cambria Math"
            run.font.size = Pt(base_font_size)
            run.font.color.rgb = RGBColor(0, 108, 76)
        else:
            run = paragraph.add_run(token)
            run.font.name = "Consolas" if is_code else "Calibri"
            run.font.size = Pt(base_font_size)
            run.font.color.rgb = RGBColor(30, 41, 59)

def build_docx_from_markdown(md_path, docx_path):
    with open(md_path, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    doc = docx.Document()
    add_header_footer(doc)

    normal_style = doc.styles['Normal']
    normal_style.font.name = 'Calibri'
    normal_style.font.size = Pt(11)
    normal_style.font.color.rgb = RGBColor(30, 41, 59)

    i = 0
    in_code_block = False
    code_lines = []
    
    while i < len(lines):
        line = lines[i].rstrip('\r\n')

        # Code block handling
        if line.strip().startswith('```'):
            if in_code_block:
                # End of code block
                code_text = '\n'.join(code_lines)
                table = doc.add_table(rows=1, cols=1)
                table.alignment = WD_TABLE_ALIGNMENT.CENTER
                cell = table.cell(0, 0)
                set_cell_background(cell, "F4F6F5")
                set_cell_margins(cell, top=140, bottom=140, left=180, right=180)
                cp = cell.paragraphs[0]
                cp.paragraph_format.space_before = Pt(0)
                cp.paragraph_format.space_after = Pt(0)
                cp.paragraph_format.line_spacing = 1.05
                run = cp.add_run(code_text)
                run.font.name = "Consolas"
                run.font.size = Pt(9.0)
                run.font.color.rgb = RGBColor(33, 43, 54)
                set_table_borders(table, color="D1DCD6", sz="4", val="single")

                # Spacing after code block
                p_spacer = doc.add_paragraph()
                p_spacer.paragraph_format.space_before = Pt(0)
                p_spacer.paragraph_format.space_after = Pt(4)
                code_lines = []
                in_code_block = False
            else:
                in_code_block = True
                code_lines = []
            i += 1
            continue

        if in_code_block:
            code_lines.append(line)
            i += 1
            continue

        # Markdown Table handling
        if line.strip().startswith('|') and '|' in line.strip()[1:]:
            table_lines = []
            while i < len(lines) and lines[i].strip().startswith('|'):
                table_lines.append(lines[i].strip())
                i += 1

            # Process table
            parsed_rows = []
            for tl in table_lines:
                # check if separator line |---|---|
                cleaned = re.sub(r'[\s\-:|]', '', tl)
                if cleaned == '':
                    continue
                cells = [c.strip() for c in tl.strip('|').split('|')]
                parsed_rows.append(cells)

            if parsed_rows:
                num_cols = max(len(r) for r in parsed_rows)
                # Normalize row cell count
                norm_rows = []
                for r in parsed_rows:
                    if len(r) < num_cols:
                        r = r + [''] * (num_cols - len(r))
                    norm_rows.append(r[:num_cols])

                t = doc.add_table(rows=len(norm_rows), cols=num_cols)
                t.alignment = WD_TABLE_ALIGNMENT.CENTER
                set_table_borders(t, color="D0DDD7", sz="4", val="single")

                for r_idx, row_data in enumerate(norm_rows):
                    row = t.rows[r_idx]
                    is_header = (r_idx == 0)
                    for c_idx, cell_value in enumerate(row_data):
                        cell = row.cells[c_idx]
                        set_cell_margins(cell, top=100, bottom=100, left=140, right=140)
                        cp = cell.paragraphs[0]
                        cp.paragraph_format.space_before = Pt(0)
                        cp.paragraph_format.space_after = Pt(0)
                        cp.paragraph_format.line_spacing = 1.1

                        if is_header:
                            set_cell_background(cell, "006C4C") # Emerald green
                            append_formatted_text(cp, f"**{cell_value}**", base_font_size=10)
                            for run in cp.runs:
                                run.font.color.rgb = RGBColor(255, 255, 255)
                        else:
                            bg = "F9FBFA" if (r_idx % 2 == 1) else "FFFFFF"
                            set_cell_background(cell, bg)
                            append_formatted_text(cp, cell_value, base_font_size=9.5)

                p_after_t = doc.add_paragraph()
                p_after_t.paragraph_format.space_before = Pt(0)
                p_after_t.paragraph_format.space_after = Pt(6)
            continue

        stripped = line.strip()

        # Blank line
        if not stripped:
            i += 1
            continue

        # Horizontal rule
        if stripped in ['---', '***', '___']:
            # Render as subtle divider or skip
            i += 1
            continue

        # Headings
        if stripped.startswith('# '):
            text = stripped[2:].strip()
            p = doc.add_paragraph()
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p.paragraph_format.space_before = Pt(18)
            p.paragraph_format.space_after = Pt(4)
            run = p.add_run(text)
            run.font.name = "Calibri"
            run.font.size = Pt(22)
            run.font.bold = True
            run.font.color.rgb = RGBColor(0, 108, 76) # Primary Emerald
            i += 1
            continue

        if stripped.startswith('## '):
            text = stripped[3:].strip()
            # If it's a major chapter, add page break except first one
            p = doc.add_paragraph()
            p.paragraph_format.space_before = Pt(16)
            p.paragraph_format.space_after = Pt(4)
            p.paragraph_format.keep_with_next = True
            run = p.add_run(text)
            run.font.name = "Calibri"
            run.font.size = Pt(15)
            run.font.bold = True
            run.font.color.rgb = RGBColor(0, 108, 76)
            i += 1
            continue

        if stripped.startswith('### '):
            text = stripped[4:].strip()
            p = doc.add_paragraph()
            p.paragraph_format.space_before = Pt(12)
            p.paragraph_format.space_after = Pt(3)
            p.paragraph_format.keep_with_next = True
            run = p.add_run(text)
            run.font.name = "Calibri"
            run.font.size = Pt(12.5)
            run.font.bold = True
            run.font.color.rgb = RGBColor(76, 102, 89) # Sage Green
            i += 1
            continue

        if stripped.startswith('#### '):
            text = stripped[5:].strip()
            p = doc.add_paragraph()
            p.paragraph_format.space_before = Pt(8)
            p.paragraph_format.space_after = Pt(2)
            p.paragraph_format.keep_with_next = True
            run = p.add_run(text)
            run.font.name = "Calibri"
            run.font.size = Pt(11)
            run.font.bold = True
            run.font.color.rgb = RGBColor(50, 60, 55)
            i += 1
            continue

        # Bullet list item
        if stripped.startswith('- ') or stripped.startswith('* '):
            text = stripped[2:].strip()
            p = doc.add_paragraph(style='List Bullet')
            p.paragraph_format.space_before = Pt(0)
            p.paragraph_format.space_after = Pt(3)
            p.paragraph_format.line_spacing = 1.15
            append_formatted_text(p, text)
            i += 1
            continue

        # Numbered list item
        num_match = re.match(r'^(\d+)\.\s+(.*)$', stripped)
        if num_match:
            num = num_match.group(1)
            text = num_match.group(2)
            p = doc.add_paragraph(style='List Number')
            p.paragraph_format.space_before = Pt(0)
            p.paragraph_format.space_after = Pt(3)
            p.paragraph_format.line_spacing = 1.15
            append_formatted_text(p, text)
            i += 1
            continue

        # Blockquote / Note
        if stripped.startswith('> '):
            text = stripped[2:].strip()
            table = doc.add_table(rows=1, cols=1)
            table.alignment = WD_TABLE_ALIGNMENT.CENTER
            cell = table.cell(0, 0)
            set_cell_background(cell, "F2F7F4")
            set_cell_margins(cell, top=80, bottom=80, left=140, right=140)
            cp = cell.paragraphs[0]
            cp.paragraph_format.space_before = Pt(0)
            cp.paragraph_format.space_after = Pt(0)
            append_formatted_text(cp, text)
            set_table_borders(table, color="006C4C", sz="8", val="single")
            i += 1
            continue

        # Math centered equation
        if stripped.startswith('$$') and stripped.endswith('$$'):
            formula = stripped[2:-2].strip()
            p = doc.add_paragraph()
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            p.paragraph_format.space_before = Pt(6)
            p.paragraph_format.space_after = Pt(6)
            run = p.add_run(formula)
            run.font.name = "Cambria Math"
            run.font.size = Pt(11.5)
            run.font.bold = True
            run.font.color.rgb = RGBColor(0, 108, 76)
            i += 1
            continue

        # Normal text paragraph
        add_styled_paragraph(doc, stripped, space_before=0, space_after=5)
        i += 1

    doc.save(docx_path)
    print(f"Successfully generated DOCX at: {docx_path}")

if __name__ == "__main__":
    src_md = os.path.join("docs", "Software_Requirements_Specification_v1.1.md")
    dest_docx_1 = "Software Requirements Specification (SRS).docx"
    dest_docx_2 = os.path.join("docs", "Software_Requirements_Specification_v1.1.docx")
    
    print("Generating root DOCX...")
    build_docx_from_markdown(src_md, dest_docx_1)
    
    print("Generating docs DOCX...")
    build_docx_from_markdown(src_md, dest_docx_2)
