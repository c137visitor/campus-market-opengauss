# -*- coding: utf-8 -*-
"""把 实验报告.md 的内容填入课程 Word 模板的"二、实验内容与步骤"（1~8 节）。
模板原文件不动，结果另存为 -填写版.docx。
"""
import re
import os
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

MD = r"d:/gjxwork/3th_up/数据库系统原理/web/实验报告.md"
DIR = r"d:/gjxwork/3th_up/数据库系统原理/数据库系统原理2026"
TPL = os.path.join(DIR, "00-05-01-组号-计24X-学号-姓名-实验报告1v2026.docx")
OUT = os.path.join(DIR, "00-05-01-组号-计24X-学号-姓名-实验报告1v2026-填写版.docx")
IMG = r"d:/gjxwork/3th_up/数据库系统原理/web/images"
I = lambda name: os.path.join(IMG, name)

SEC_NUM = {'一': '1', '二': '2', '三': '3', '四': '4', '五': '5', '六': '6', '七': '7', '八': '8'}
TPL_HEAD = {'1': '1、项目概述', '2': '2、项目的需求分析', '3': '3、项目的总体设计',
            '4': '4、项目的详细设计', '5': '5、项目的实现', '6': '6、项目的测试',
            '7': '7、项目的部署', '8': '8、项目的进一步改进'}

# ---------------- markdown 解析 ----------------
TOKEN = re.compile(r'(\*\*.+?\*\*|`[^`]+`)')

def parse_md(path):
    lines = open(path, encoding='utf-8').read().splitlines()
    start = next(i for i, l in enumerate(lines) if re.match(r'^## 一、', l))
    blocks = {}          # section -> list of blocks
    cur = None
    i = start

    def emit(b):
        blocks.setdefault(cur, []).append(b)

    while i < len(lines):
        line = lines[i]
        s = line.strip()

        m = re.match(r'^## ([一二三四五六七八])、', s)
        if m:
            cur = SEC_NUM[m.group(1)]
            i += 1
            continue
        if re.match(r'^## 附录', s):
            cur = 'appendix'
            emit(('h2', '附录：项目源码结构'))
            i += 1
            continue
        if not s:
            i += 1
            continue
        if s == '---':
            i += 1
            continue

        # 代码块
        if s.startswith('```'):
            lang = s[3:].strip()
            body = []
            i += 1
            while i < len(lines) and not lines[i].strip().startswith('```'):
                body.append(lines[i])
                i += 1
            i += 1
            text = '\n'.join(body)
            if lang == 'mermaid':
                emit(('img', (I('屏幕截图 2026-12-12 214246.png'),
                             '图 3-2 校园二手交易平台 E-R 图')))
            elif text.lstrip().startswith('浏览器 (Vue 3 单页应用)'):
                emit(('placeholder', '（此处插入：系统架构图）'))
                emit(('caption', '图 3-1 系统架构图'))
            else:
                emit(('code', text))
            continue

        # 标题
        if s.startswith('#### '):
            emit(('h4', s[5:].strip()))
            i += 1
            continue
        if s.startswith('### '):
            emit(('h3', s[4:].strip()))
            i += 1
            continue

        # 表格
        if s.startswith('|'):
            rows = []
            while i < len(lines) and lines[i].strip().startswith('|'):
                raw = lines[i].strip().strip('|')
                cells = [c.strip() for c in re.split(r'(?<!\\)\|', raw)]
                if not re.match(r'^[\s:\-]+$', ''.join(cells)):
                    rows.append(cells)
                i += 1
            if rows:
                emit(('table', rows))
            continue

        # 引用
        if s.startswith('> '):
            emit(('quote', s[2:].strip()))
            i += 1
            continue

        # 列表
        if re.match(r'^[-*] ', s):
            emit(('li', s))
            i += 1
            continue
        if re.match(r'^\d+\. ', s):
            emit(('li', s))
            i += 1
            continue

        emit(('p', s))
        i += 1

    # ---- 合成插图（放在各节末尾）----
    def append(section, block):
        blocks.setdefault(section, []).append(block)

    # 3.2.5 之后：数据库实物截图
    lst = blocks.setdefault('3', [])
    pos = next((k for k, b in enumerate(lst) if b[0] == 'h3' and b[1].startswith('3.3')), len(lst))
    pics = [('img', (I('屏幕截图 2026-12-12 214401.png'),
                     '图 3-3 openGauss 数据库 goods 表数据（Navicat 可视化工具）')),
            ('img', (I('屏幕截图 2026-12-12 214547.png'),
                     '图 3-4 触发器函数 fn_report_auto_off 定义（Navicat）'))]
    lst[pos:pos] = pics

    # 五、项目实现 末尾：界面展示
    lst5 = blocks.setdefault('5', [])
    lst5 += [('h3', '5.4 系统界面展示'),
             ('img', (I('屏幕截图 2026-12-12 214716.png'), '图 5-1 平台首页（商品列表 / 搜索 / 分类 / 排序）')),
             ('img', (I('屏幕截图 2026-12-12 214745.png'), '图 5-2 登录 / 注册页面')),
             ('img', (I('屏幕截图 2026-12-12 214853.png'), '图 5-3 商品详情页（收藏 / 立即购买 / 举报）')),
             ('img', (I('屏幕截图 2026-12-12 215110.png'), '图 5-4 下单确认与购买成功提示')),
             ('img', (I('屏幕截图 2026-12-12 214931.png'), '图 5-5 管理后台（平台概览 / 分类销售统计视图 / 商品管理）'))]

    # 七、项目部署 末尾：部署验证截图
    lst7 = blocks.setdefault('7', [])
    lst7 += [('p', '部署验证截图如下：'),
             ('img', (I('屏幕截图 2026-12-12 224614.png'), '图 7-1 docker compose up 三容器启动结果')),
             ('img', (I('屏幕截图 2026-12-12 224837.png'), '图 7-2 数据库容器自动初始化日志（[init] 输出）'))]
    return blocks


# ---------------- docx 写入 ----------------
def add_runs(p, text, size=None, bold=False, color=None):
    for tok in TOKEN.split(text):
        if not tok:
            continue
        if tok.startswith('**') and tok.endswith('**') and len(tok) > 4:
            r = p.add_run(tok[2:-2])
            r.bold = True
        elif tok.startswith('`') and tok.endswith('`') and len(tok) > 2:
            r = p.add_run(tok[1:-1])
            r.font.name = 'Consolas'
            r._element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
        else:
            r = p.add_run(tok)
            if bold:
                r.bold = True
        if size:
            r.font.size = Pt(size)
        if color:
            r.font.color.rgb = color


def ppr_insert(p, el, after_tags):
    """把 el 插入 pPr 的正确 schema 位置"""
    pPr = p._p.get_or_add_pPr()
    for tag in after_tags:
        found = pPr.find(qn(tag))
        if found is not None:
            found.addprevious(el)
            return
    pPr.append(el)


def code_para(doc, text):
    p = doc.add_paragraph()
    pPr = p._p.get_or_add_pPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:val'), 'clear'); shd.set(qn('w:color'), 'auto'); shd.set(qn('w:fill'), 'F2F2F2')
    ppr_insert(p, shd, ['w:tabs', 'w:spacing', 'w:ind', 'w:jc'])
    bdr = OxmlElement('w:pBdr')
    for side in ('top', 'left', 'bottom', 'right'):
        e = OxmlElement('w:' + side)
        e.set(qn('w:val'), 'single'); e.set(qn('w:sz'), '4')
        e.set(qn('w:space'), '2'); e.set(qn('w:color'), 'D9D9D9')
        bdr.append(e)
    ppr_insert(p, bdr, ['w:shd', 'w:tabs', 'w:spacing', 'w:ind', 'w:jc'])
    pf = p.paragraph_format
    pf.space_before = Pt(2)
    pf.space_after = Pt(4)
    pf.left_indent = Cm(0.15)
    for k, line in enumerate(text.split('\n')):
        if k:
            p.add_run().add_break()
        r = p.add_run(line)
        r.font.name = 'Consolas'
        r.font.size = Pt(8)
        r._element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    return p


def table_el(doc, rows):
    ncol = max(len(r) for r in rows)
    tbl = doc.add_table(rows=len(rows), cols=ncol)
    tbl.style = 'Table Grid'
    tbl.autofit = True
    layout = OxmlElement('w:tblLayout'); layout.set(qn('w:type'), 'autofit')
    tbl._tbl.tblPr.append(layout)
    for ri, row in enumerate(rows):
        tr = tbl.rows[ri]
        for ci in range(ncol):
            cell = tr.cells[ci]
            txt = row[ci] if ci < len(row) else ''
            p = cell.paragraphs[0]
            p.paragraph_format.space_before = Pt(1)
            p.paragraph_format.space_after = Pt(1)
            add_runs(p, txt, size=9, bold=(ri == 0))
            if ri == 0:
                tcPr = cell._tc.get_or_add_tcPr()
                shd = OxmlElement('w:shd')
                shd.set(qn('w:val'), 'clear'); shd.set(qn('w:color'), 'auto'); shd.set(qn('w:fill'), 'D9D9D9')
                tcPr.append(shd)
        if ri == 0:
            trPr = tr._tr.get_or_add_trPr()
            th = OxmlElement('w:tblHeader'); th.set(qn('w:val'), 'true')
            trPr.append(th)
    return tbl


def img_para(doc, path, width_cm):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(2)
    p.add_run().add_picture(path, width=Cm(width_cm))
    return p


def caption_para(doc, text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_after = Pt(8)
    r = p.add_run(text)
    r.font.size = Pt(9)
    r.bold = True
    r.font.name = 'Times New Roman'
    r._element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    return p


def placeholder_para(doc, text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(12)
    r = p.add_run(text)
    r.italic = True
    r.font.size = Pt(10)
    r.font.color.rgb = RGBColor(0x8C, 0x8C, 0x8C)
    return p


def main():
    blocks = parse_md(MD)
    doc = Document(TPL)

    # 1) 删除模板占位说明行
    for p in list(doc.paragraphs):
        t = p.text.strip()
        if t in ('（明确的项目内容）',
                 '（包括硬件环境、软件环境、部署的步骤、测试）',
                 '（项目的优点，存在的问题，以及对项目存在问题的改进展望）'):
            p._p.getparent().remove(p._p)

    # 2) 给 1~8 标题补"负责人"，并定位锚点
    anchors = {}
    stop = None
    for p in doc.paragraphs:
        if p.text.strip().startswith('三、数据库课后实验'):
            stop = p._p
            break
    for p in doc.paragraphs:
        if stop is not None and p._p is stop:
            break
        if p.style.name != 'Heading 2':
            continue
        for num, text in TPL_HEAD.items():
            if p.text.strip().startswith(text):
                anchors[num] = p._p
                if num in ('1', '2', '3', '6', '7'):
                    owner = {'1': '高', '2': '任', '3': '高', '6': '高', '7': '廖'}[num]
                    if '负责人' not in p.text:
                        p.add_run('（负责人：%s）' % owner)

    # 3) 按节插入
    last_el = {k: v for k, v in anchors.items()}
    order = ['1', '2', '3', '4', '5', '6', '7', '8', 'appendix']

    def insert_after(anchor, el):
        anchor.addnext(el)
        return el

    for sec in order:
        if sec not in last_el and sec != 'appendix':
            continue
        if sec == 'appendix':
            anchor = last_el.get('8')
            if anchor is None:
                continue
        else:
            anchor = last_el[sec]
        for b in blocks.get(sec, []):
            kind = b[0]
            if kind == 'h2':
                p = doc.add_paragraph(b[1], style='Heading 2')
                anchor = insert_after(anchor, p._p)
            elif kind == 'h3':
                p = doc.add_paragraph(b[1], style='Heading 3')
                anchor = insert_after(anchor, p._p)
            elif kind == 'h4':
                p = doc.add_paragraph(b[1], style='Heading 4')
                anchor = insert_after(anchor, p._p)
            elif kind == 'p':
                p = doc.add_paragraph(style='Normal')
                add_runs(p, b[1])
                p.paragraph_format.first_line_indent = Cm(0.74)
                anchor = insert_after(anchor, p._p)
            elif kind == 'li':
                p = doc.add_paragraph(style='Normal')
                add_runs(p, b[1])
                p.paragraph_format.left_indent = Cm(0.74)
                anchor = insert_after(anchor, p._p)
            elif kind == 'quote':
                p = doc.add_paragraph(style='Normal')
                add_runs(p, b[1], size=9.5, color=RGBColor(0x59, 0x59, 0x59))
                p.paragraph_format.left_indent = Cm(0.6)
                anchor = insert_after(anchor, p._p)
            elif kind == 'code':
                p = code_para(doc, b[1])
                anchor = insert_after(anchor, p._p)
            elif kind == 'table':
                t = table_el(doc, b[1])
                anchor = insert_after(anchor, t._tbl)
                # 表格后空一行
                p = doc.add_paragraph(style='Normal')
                anchor = insert_after(anchor, p._p)
            elif kind == 'img':
                path, cap = b[1]
                from PIL import Image
                w, h = Image.open(path).size
                width = 15.0 if w / h > 1.2 else 12.0
                p = img_para(doc, path, width)
                anchor = insert_after(anchor, p._p)
                c = caption_para(doc, cap)
                anchor = insert_after(anchor, c._p)
            elif kind == 'placeholder':
                p = placeholder_para(doc, b[1])
                anchor = insert_after(anchor, p._p)
            elif kind == 'caption':
                c = caption_para(doc, b[1])
                anchor = insert_after(anchor, c._p)
        last_el[sec] = anchor

    doc.save(OUT)
    print('saved:', OUT)


if __name__ == '__main__':
    main()
