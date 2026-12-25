"""
Generates the 21-slide ZCOER Project Stage-I Presentation (.pptx)
in SIMPLE, CLEAR, EASY-TO-PRESENT language (with built-in Speaker Notes on every slide)
so the team can understand and present confidently in front of the review panel.
"""
from __future__ import annotations

from pathlib import Path
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE

ROOT = Path(r"C:\Users\MAITHILI\.gemini\antigravity\scratch\smart-supply-chain")
DIAG_DIR = ROOT / "docs" / "diagrams"
OUT_PPTX = ROOT / "docs" / "SmartSupply_AI_Stage1_Presentation_ZCOER.pptx"

SIDEBAR_BG = RGBColor(0xE8, 0xD8, 0xB9)
RING_BORDER = RGBColor(0xB8, 0xA0, 0x7A)
BANNER_BG = RGBColor(0xA7, 0xDC, 0xF2)
BANNER_BORDER = RGBColor(0x3B, 0x8E, 0xB8)
TEAL_HEADER = RGBColor(0x28, 0x86, 0x9E)
TABLE_ALT_1 = RGBColor(0xE8, 0xF0, 0xF3)
TABLE_ALT_2 = RGBColor(0xF6, 0xF9, 0xFA)
CREAM_HDR = RGBColor(0xFB, 0xE8, 0xC6)
NAVY_TITLE = RGBColor(0x0B, 0x2F, 0x5C)
BLUE_TITLE = RGBColor(0x0E, 0x74, 0xBC)
MAROON_HDR = RGBColor(0x8C, 0x1D, 0x1D)
DARK_TEXT = RGBColor(0x11, 0x18, 0x27)
MUTED_NUM = RGBColor(0x8C, 0x7A, 0x62)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)


def set_notes(slide, text: str):
    notes_slide = slide.notes_slide
    notes_slide.notes_text_frame.text = text


def new_slide_with_theme(prs: Presentation, slide_num: int, banner_title: str | None = None,
                         title_color: RGBColor = NAVY_TITLE, notes: str = ""):
    slide = prs.slides.add_slide(prs.slide_layouts[6])

    bar = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(1.45), Inches(7.5))
    bar.fill.solid(); bar.fill.fore_color.rgb = SIDEBAR_BG
    bar.line.color.rgb = RING_BORDER; bar.line.width = Pt(1.0)

    ring1 = slide.shapes.add_shape(MSO_SHAPE.DONUT, Inches(-0.35), Inches(-0.45), Inches(1.85), Inches(1.85))
    ring1.fill.solid(); ring1.fill.fore_color.rgb = RGBColor(0xF0, 0xE4, 0xCE)
    ring1.line.color.rgb = RING_BORDER; ring1.line.width = Pt(1.0)

    ring2 = slide.shapes.add_shape(MSO_SHAPE.DONUT, Inches(0.25), Inches(1.05), Inches(1.45), Inches(1.45))
    ring2.fill.solid(); ring2.fill.fore_color.rgb = RGBColor(0xDF, 0xCB, 0xA4)
    ring2.line.color.rgb = RING_BORDER; ring2.line.width = Pt(1.0)

    if banner_title is not None:
        hdr = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(1.65), Inches(0.32), Inches(11.15), Inches(0.82))
        hdr.fill.solid(); hdr.fill.fore_color.rgb = BANNER_BG
        hdr.line.color.rgb = BANNER_BORDER; hdr.line.width = Pt(1.2)
        tf = hdr.text_frame
        tf.word_wrap = True
        tf.vertical_anchor = MSO_ANCHOR.MIDDLE
        tf.margin_left = Inches(0.22)
        r = tf.paragraphs[0].add_run()
        r.text = banner_title
        r.font.name = "Georgia"; r.font.size = Pt(30); r.font.bold = True; r.font.color.rgb = title_color

    sn = slide.shapes.add_textbox(Inches(12.45), Inches(7.05), Inches(0.75), Inches(0.32))
    sp = sn.text_frame.paragraphs[0]; sp.alignment = PP_ALIGN.RIGHT
    sr = sp.add_run(); sr.text = str(slide_num)
    sr.font.name = "Times New Roman"; sr.font.size = Pt(12); sr.font.color.rgb = MUTED_NUM

    if notes:
        set_notes(slide, notes)
    return slide


def add_bullets_box(slide, items: list[str], top: float = 1.55, font_size: int = 21,
                    bullet_char: str = "•  ", bold_prefixes: bool = True,
                    space_after: int = 14, left: float = 1.85, width: float = 10.85, height: float = 5.35):
    tb = slide.shapes.add_textbox(Inches(left), Inches(top), Inches(width), Inches(height))
    tf = tb.text_frame; tf.word_wrap = True
    for idx, text in enumerate(items):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.space_after = Pt(space_after)
        p.line_spacing = 1.28

        if bullet_char:
            rb = p.add_run(); rb.text = bullet_char
            rb.font.name = "Times New Roman"; rb.font.size = Pt(font_size); rb.font.bold = True; rb.font.color.rgb = TEAL_HEADER

        if bold_prefixes and ":" in text and not text.startswith("["):
            prefix, rest = text.split(":", 1)
            r1 = p.add_run(); r1.text = prefix + ":"
            r1.font.name = "Times New Roman"; r1.font.size = Pt(font_size); r1.font.bold = True; r1.font.color.rgb = DARK_TEXT
            r2 = p.add_run(); r2.text = rest
            r2.font.name = "Times New Roman"; r2.font.size = Pt(font_size); r2.font.color.rgb = DARK_TEXT
        else:
            r = p.add_run(); r.text = text
            r.font.name = "Times New Roman"; r.font.size = Pt(font_size); r.font.color.rgb = DARK_TEXT


def add_paragraph_box(slide, paragraphs: list[str], top: float = 1.68, font_size: int = 21):
    tb = slide.shapes.add_textbox(Inches(1.85), Inches(top), Inches(10.8), Inches(5.1))
    tf = tb.text_frame; tf.word_wrap = True
    for idx, txt in enumerate(paragraphs):
        p = tf.paragraphs[0] if idx == 0 else tf.add_paragraph()
        p.alignment = PP_ALIGN.JUSTIFY
        p.space_after = Pt(18)
        p.line_spacing = 1.38
        r = p.add_run(); r.text = txt
        r.font.name = "Times New Roman"; r.font.size = Pt(font_size); r.font.color.rgb = DARK_TEXT


def add_styled_table(slide, headers: list[str], rows: list[list[str]], col_widths: list[float],
                     left: float = 1.65, top: float = 1.32, height: float = 5.60,
                     hdr_size: int = 12, body_size: int = 10.5):
    shape = slide.shapes.add_table(1 + len(rows), len(headers),
                                   Inches(left), Inches(top), Inches(sum(col_widths)), Inches(height))
    table = shape.table
    for j, w in enumerate(col_widths):
        table.columns[j].width = Inches(w)

    for j, h in enumerate(headers):
        cell = table.cell(0, j)
        cell.fill.solid(); cell.fill.fore_color.rgb = TEAL_HEADER
        cell.vertical_anchor = MSO_ANCHOR.MIDDLE
        p = cell.text_frame.paragraphs[0]; p.alignment = PP_ALIGN.CENTER
        r = p.add_run(); r.text = h
        r.font.name = "Times New Roman"; r.font.size = Pt(hdr_size); r.font.bold = True; r.font.color.rgb = WHITE

    for i, row in enumerate(rows, start=1):
        bg = TABLE_ALT_1 if i % 2 == 1 else TABLE_ALT_2
        for j, val in enumerate(row):
            cell = table.cell(i, j)
            cell.fill.solid(); cell.fill.fore_color.rgb = bg
            cell.vertical_anchor = MSO_ANCHOR.TOP
            p = cell.text_frame.paragraphs[0]
            p.alignment = PP_ALIGN.CENTER if (len(headers) == 7 and j == 2) else PP_ALIGN.LEFT
            r = p.add_run(); r.text = val
            r.font.name = "Times New Roman"; r.font.size = Pt(body_size); r.font.color.rgb = DARK_TEXT


def build_presentation():
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)

    # SLIDE 1: TITLE SLIDE
    s1 = new_slide_with_theme(
        prs, 1, None,
        notes="Good morning respected panel members. We are presenting our Project Stage-I Review II on 'AI-Powered Smart Supply Chain and Inventory Management System', guided by our project guide."
    )
    hdr_box = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(1.65), Inches(0.22), Inches(11.2), Inches(1.88))
    hdr_box.fill.solid(); hdr_box.fill.fore_color.rgb = WHITE
    hdr_box.line.color.rgb = DARK_TEXT; hdr_box.line.width = Pt(1.2)
    htf = hdr_box.text_frame; htf.word_wrap = True; htf.vertical_anchor = MSO_ANCHOR.MIDDLE
    for idx, (txt, sz) in enumerate([
        ("ZEAL EDUCATION SOCIETY'S", 16),
        ("ZEAL COLLEGE OF ENGINEERING AND RESEARCH", 18),
        ("NARHE  |  PUNE - 41  |  INDIA", 15),
        ("DEPARTMENT OF COMPUTER ENGINEERING", 19),
    ]):
        p = htf.paragraphs[0] if idx == 0 else htf.add_paragraph()
        p.alignment = PP_ALIGN.CENTER; p.space_after = Pt(4)
        r = p.add_run(); r.text = txt
        r.font.name = "Times New Roman"; r.font.size = Pt(sz); r.font.bold = True; r.font.color.rgb = DARK_TEXT

    ay = s1.shapes.add_textbox(Inches(2.3), Inches(2.22), Inches(4.5), Inches(0.4))
    r = ay.text_frame.paragraphs[0].add_run(); r.text = "Academic Year: 2025-26"; r.font.name = "Times New Roman"; r.font.size = Pt(18); r.font.bold = True

    sem = s1.shapes.add_textbox(Inches(9.6), Inches(2.22), Inches(2.8), Inches(0.4))
    p = sem.text_frame.paragraphs[0]; p.alignment = PP_ALIGN.RIGHT
    r = p.add_run(); r.text = "Semester: I"; r.font.name = "Times New Roman"; r.font.size = Pt(18); r.font.bold = True

    tb = s1.shapes.add_textbox(Inches(1.85), Inches(2.68), Inches(10.8), Inches(1.55))
    tf = tb.text_frame; tf.word_wrap = True
    p1 = tf.paragraphs[0]; p1.alignment = PP_ALIGN.CENTER
    r1 = p1.add_run(); r1.text = "Project Stage-I Review II\nPresentation on"; r1.font.name = "Times New Roman"; r1.font.size = Pt(17)
    p2 = tf.add_paragraph(); p2.alignment = PP_ALIGN.CENTER; p2.space_before = Pt(6)
    r2 = p2.add_run(); r2.text = "“AI-Powered Smart Supply Chain & Inventory\nManagement System”"
    r2.font.name = "Georgia"; r2.font.size = Pt(24); r2.font.bold = True; r2.font.color.rgb = BLUE_TITLE

    st_shape = s1.shapes.add_table(5, 3, Inches(3.85), Inches(4.25), Inches(6.9), Inches(2.05))
    st = st_shape.table
    st.columns[0].width = Inches(0.8); st.columns[1].width = Inches(4.1); st.columns[2].width = Inches(2.0)
    for j, h in enumerate(["S.N.", "Name of the student", "Roll No"]):
        c = st.cell(0, j); c.fill.solid(); c.fill.fore_color.rgb = CREAM_HDR; c.vertical_anchor = MSO_ANCHOR.MIDDLE
        p = c.text_frame.paragraphs[0]; p.alignment = PP_ALIGN.CENTER
        r = p.add_run(); r.text = h; r.font.name = "Times New Roman"; r.font.size = Pt(14); r.font.bold = True
    for i in range(1, 5):
        for j, v in enumerate([f"{i}.", f"[Student Name {i}]", f"[Roll No {i}]"]):
            c = st.cell(i, j); c.fill.solid(); c.fill.fore_color.rgb = WHITE; c.vertical_anchor = MSO_ANCHOR.MIDDLE
            p = c.text_frame.paragraphs[0]; p.alignment = PP_ALIGN.CENTER if j != 1 else PP_ALIGN.LEFT
            r = p.add_run(); r.text = v; r.font.name = "Times New Roman"; r.font.size = Pt(13)

    gb = s1.shapes.add_textbox(Inches(3.85), Inches(6.48), Inches(6.9), Inches(0.8))
    gp1 = gb.text_frame.paragraphs[0]; gp1.alignment = PP_ALIGN.CENTER
    gr1 = gp1.add_run(); gr1.text = "Guided By:"; gr1.font.name = "Times New Roman"; gr1.font.size = Pt(17); gr1.font.bold = True
    gp2 = gb.text_frame.add_paragraph(); gp2.alignment = PP_ALIGN.CENTER
    gr2 = gp2.add_run(); gr2.text = "[Project Guide Name]"; gr2.font.name = "Georgia"; gr2.font.size = Pt(18); gr2.font.bold = True; gr2.font.color.rgb = BLUE_TITLE

    # SLIDE 2: INDEX
    s2 = new_slide_with_theme(
        prs, 2, "INDEX", DARK_TEXT,
        notes="Here is the outline of our presentation: we will start with Introduction, Objectives, Problem Statement, and Motivation, then discuss our Literature Survey, System Architecture, Methodology, Requirements, Comparison, Expected Outcomes, Applications, Conclusion, and References."
    )
    box2 = s2.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(1.65), Inches(1.32), Inches(11.15), Inches(5.65))
    box2.fill.solid(); box2.fill.fore_color.rgb = WHITE
    box2.line.color.rgb = TEAL_HEADER; box2.line.width = Pt(2.0)
    add_bullets_box(s2, [
        "Introduction", "Objective", "Problem Statement", "Motivation",
        "Literature Survey", "Proposed System’s Architecture",
        "Algorithms / Methodology", "Hardware and Software Requirements",
        "Comparison With Existing Systems", "Expected Outcomes",
        "Applications", "Conclusion", "References"
    ], top=1.48, font_size=18, bullet_char="➤   ", bold_prefixes=False, space_after=5, left=1.95, width=10.5, height=5.35)

    # SLIDE 3: INTRODUCTION (Simple & Clear)
    s3 = new_slide_with_theme(
        prs, 3, "INTRODUCTION", DARK_TEXT,
        notes="Every shop, warehouse, and online store needs the right amount of stock at the right time. Our project, SmartSupply AI, is a smart web application that tracks stock in real time, uses Python Machine Learning to predict future sales, alerts managers before stock runs out, and helps place supplier orders easily."
    )
    add_paragraph_box(s3, [
        "Every retail store, warehouse, and online business depends on proper inventory management. Keeping too little stock causes lost sales, while keeping too much stock wastes money and warehouse space.",
        "Our project, “AI-Powered Smart Supply Chain & Inventory Management System” (SmartSupply AI), is a web-based platform built using Java Spring Boot, MySQL, Python Machine Learning, and a clean web dashboard.",
        "Instead of guessing how much stock to order, the system studies past sales data, predicts future product demand, automatically gives low-stock alerts, and suggests the exact quantity to reorder from suppliers."
    ], top=1.70, font_size=21)

    # SLIDE 4: OBJECTIVE (Simple & Clear)
    s4 = new_slide_with_theme(
        prs, 4, "OBJECTIVE", DARK_TEXT,
        notes="Our five main goals are: first, secure role-based login for Admin, Manager, and Staff; second, real-time tracking of products, suppliers, sales, and multiple warehouses; third, predicting future demand using Machine Learning; fourth, automatic low-stock alerts with exact reorder suggestions and purchase orders; and fifth, clear visual charts and reports."
    )
    add_bullets_box(s4, [
        "Secure Role-Based Access: Give separate login permissions to Admin, Manager, and Warehouse Staff.",
        "Centralized Stock & Sales Tracking: Manage products, suppliers, daily sales, and multiple warehouses in one place.",
        "AI Demand Forecasting: Use past sales data and Machine Learning to predict how many units will be needed next month.",
        "Smart Low-Stock Alerts & Reordering: Automatically warn managers before stock runs out and help create supplier Purchase Orders in one click.",
        "Clear Dashboard & Reports: Show easy-to-read charts, sales trends, unusual demand spikes, and downloadable CSV/PDF reports."
    ], top=1.55, font_size=20, space_after=15)

    # SLIDE 5: PROBLEM STATEMENT (Simple & Clear)
    s5 = new_slide_with_theme(
        prs, 5, "PROBLEM STATEMENT", DARK_TEXT,
        notes="Right now, most small and medium businesses still use Excel sheets or basic billing software. Those tools cannot predict future demand and only tell you about a shortage after the product is already finished. Our project solves this by combining live stock tracking with AI prediction and automated reorder suggestions."
    )
    add_paragraph_box(s5, [
        "Many small and medium businesses still manage their stock using spreadsheets or basic billing software. These manual methods often lead to human mistakes, poor visibility across warehouses, and delayed ordering.",
        "Because existing basic tools only record past sales and use fixed stock limits, businesses often face sudden stockouts during busy seasons or dead stock during slow months.",
        "This project solves that problem by building a smart, affordable web system that tracks live stock, predicts future demand using Machine Learning, alerts managers early, and automates supplier reordering."
    ], top=1.70, font_size=21)

    # SLIDE 6: MOTIVATION (Simple & Clear)
    s6 = new_slide_with_theme(
        prs, 6, "MOTIVATION", DARK_TEXT,
        notes="We chose this project because real businesses lose a lot of money from both stockouts and overstocking. Big ERP systems like SAP are very costly for small businesses. With Java, MySQL, and Python ML, we can build an affordable and intelligent system that anyone can use."
    )
    add_bullets_box(s6, [
        "Manual stock counting across hundreds of products takes a lot of time and causes frequent entry mistakes.",
        "Businesses often realize an item is out of stock only when a customer order fails.",
        "Buying too much slow-moving stock blocks business money and wastes warehouse space.",
        "Past sales data already hides weekly and seasonal patterns that Machine Learning can easily learn.",
        "Commercial AI ERP software is too expensive for small businesses, so there is a strong need for an affordable, easy-to-use smart inventory platform."
    ], top=1.60, font_size=20, space_after=15)

    # SLIDE 7: LITERATURE REVIEW (Papers 1–5 — Simple Language)
    s7 = new_slide_with_theme(
        prs, 7, "LITERATURE REVIEW", MAROON_HDR,
        notes="We reviewed 10 recent research papers from 2023 to 2025. The first five studies show that Machine Learning models like Random Forest and XGBoost predict product demand much better than simple averages, and combining ML with ABC product grouping improves stock planning."
    )
    add_styled_table(
        s7,
        ["Publisher", "Author", "Year", "Paper Name", "Objective", "Method Used", "Gap / Limitation"],
        [
            ["IJACSA", "J. Li et al.", "2025", "A Review of AI in Inventory Management", "Study AI methods used in inventory control", "Reviewed 87 AI and ML research papers", "Only a survey; no complete working web app"],
            ["Operations Research Perspectives", "R. Bergsma et al.", "2025", "ML Approaches in Inventory Control Optimization", "Compare ML methods for reorder planning", "Reviewed 122 ML optimization papers", "Focuses on math; lacks full software deployment"],
            ["OPSEARCH", "J. C. Gutiérrez et al.", "2025", "Benefits & Challenges of Inventory Control Using ML", "Identify real-world ML adoption issues", "Reviewed 81 inventory ML studies", "Notes cold-start new items & database gaps"],
            ["IEEE (IDCIoT)", "S. Bailkar et al.", "2024", "Smart Inventory Optimization Using ML", "Improve stock grouping and prediction", "Random Forest, Decision Trees & ABC analysis", "No multi-warehouse or supplier order flow"],
            ["IEEE (ICAAIC)", "S. Singh & D. S. Irene", "2024", "Inventory Management & Sales Prediction Using XGBoost", "Predict retail sales accurately", "XGBoost model with seasonal sales data", "Struggles when new products have little history"],
        ],
        [1.35, 1.35, 0.65, 2.35, 1.85, 1.85, 1.85],
        hdr_size=12, body_size=10
    )

    # SLIDE 8: LITERATURE REVIEW (Papers 6–10 — Simple Language)
    s8 = new_slide_with_theme(
        prs, 8, "LITERATURE REVIEW", MAROON_HDR,
        notes="The next five papers confirm that using past sales trends, linking forecasts directly to reorder quantities, and giving managers a simple web dashboard reduces stockouts. However, most studies lacked multi-warehouse transfers, purchase order tracking, and automatic handling of brand-new products—which our system adds."
    )
    add_styled_table(
        s8,
        ["Publisher", "Author", "Year", "Paper Name", "Objective", "Method Used", "Gap / Limitation"],
        [
            ["Retail ML Study", "P. Kheawpeam & S. Sinthupinyo", "2023", "Multi-Channel Retail Demand Forecasting Using ML", "Predict short and medium-term demand", "Used past-day sales, averages & calendar dates", "Needs retraining when market demand changes"],
            ["Supply Chain Analytics", "M. Seyedan et al.", "2023", "Order-Up-To Inventory Model Using Demand Forecasting", "Link predicted demand to order quantity", "Ensemble forecasting + dynamic reorder level", "Assumes supplier delivery time never changes"],
            ["WJARR", "O. R. Amosu et al.", "2024", "AI-Driven Demand Forecasting for Inventory", "Reduce stockouts and storage costs", "ML prediction paired with low-stock alerts", "No built-in Purchase Order or delivery tracking"],
            ["Retail Benchmark", "P. Ramos et al.", "2023", "ML for Retail Inventory Planning: Empirical Study", "Compare linear, tree & deep learning models", "Tested models using RMSE and MAE error", "Tree models beat complex deep learning on sales tables"],
            ["SME Smart IMS", "A. Sharma et al.", "2024", "Web-Based Smart Inventory System for SMEs", "Build an easy predictive dashboard for SMEs", "Database connected to Python ML scripts", "Lacks multi-warehouse transfer & spike alerts"],
        ],
        [1.35, 1.35, 0.65, 2.35, 1.85, 1.85, 1.85],
        hdr_size=12, body_size=10
    )

    # SLIDE 9: PROPOSED SYSTEM'S ARCHITECTURE
    s9 = new_slide_with_theme(
        prs, 9, "PROPOSED SYSTEM’S ARCHITECTURE:", NAVY_TITLE,
        notes="This diagram shows how our whole system works together. Users log in through the web portal. Spring Boot checks their role and saves all sales, warehouse transfers, and product updates into MySQL. Then our Python ML service reads the sales history, predicts future demand, checks if stock is below the reorder point, triggers low-stock alerts, and lets managers create a Purchase Order and receive goods back into stock."
    )
    wf_img = DIAG_DIR / "fig_1_system_workflow.png"
    s9.shapes.add_picture(str(wf_img), Inches(2.05), Inches(1.26), width=Inches(10.25))

    # SLIDE 10: ALGORITHMS / METHODOLOGY (Part 1: How Users Use the System)
    s10 = new_slide_with_theme(
        prs, 10, "ALGORITHMS / METHODOLOGY:", NAVY_TITLE,
        notes="Here is the simple step-by-step workflow of how Admin, Manager, and Staff use the platform every day—from logging in and recording sales, all the way to receiving supplier stock back into the warehouse."
    )
    sub10 = s10.shapes.add_textbox(Inches(1.85), Inches(1.34), Inches(10.8), Inches(0.45))
    r = sub10.text_frame.paragraphs[0].add_run(); r.text = "Step-by-Step Working Flow (Admin / Manager / Staff):"; r.font.name = "Times New Roman"; r.font.size = Pt(20); r.font.bold = True
    add_bullets_box(s10, [
        "1.  User logs in securely; the system opens menus based on their role (Admin, Manager, or Staff).",
        "2.  Admin / Manager adds warehouses, suppliers (with delivery time in days), and products.",
        "3.  Staff records daily customer sales, stock updates, or transfers between warehouses (or uploads a CSV file).",
        "4.  The backend automatically updates stock counts in the database and saves a history log.",
        "5.  Manager clicks 'Run AI Forecast' for one product or all products together.",
        "6.  If available stock is lower than the predicted need, the system creates a Low-Stock Alert.",
        "7.  Manager reviews the alert and creates a supplier Purchase Order (PO) in one click.",
        "8.  When goods arrive, Staff clicks 'Receive Goods' — stock increases and the alert is closed automatically."
    ], top=1.90, font_size=18.5, bullet_char="", bold_prefixes=False, space_after=9)

    # SLIDE 11: ALGORITHMS / METHODOLOGY (Part 2: How AI Predicts Demand — Simple!)
    s11 = new_slide_with_theme(
        prs, 11, "ALGORITHMS / METHODOLOGY:", NAVY_TITLE,
        notes="This slide explains our Python AI logic in simple steps. First, it cleans past sales data. If a product is brand new with less than 28 days of data, it uses the average of similar products in that category. Otherwise, it trains 4 ML models—Linear Regression, Random Forest, Gradient Boosting, and XGBoost—and automatically picks the model with the lowest error. Finally, it calculates the Reorder Point and exact order quantity using predicted daily demand and supplier delivery days."
    )
    sub11 = s11.shapes.add_textbox(Inches(1.85), Inches(1.32), Inches(10.8), Inches(0.45))
    r = sub11.text_frame.paragraphs[0].add_run(); r.text = "How Our AI Predicts Demand & Calculates Reorder Quantity:"; r.font.name = "Times New Roman"; r.font.size = Pt(20); r.font.bold = True
    add_bullets_box(s11, [
        "1.  Collect & Clean Data: Read past daily sales, fill missing days with zero, and smooth sudden abnormal jumps.",
        "2.  Handle Brand-New Products: If a product has fewer than 28 days of sales, estimate demand from its category average.",
        "3.  Create Smart Features: Use yesterday's sales, last week's sales, 7-day average, weekends, and month/season.",
        "4.  Test 4 ML Models: Train Linear Regression, Random Forest, Gradient Boosting, and XGBoost on past dates.",
        "5.  Pick the Best Model: Compare prediction errors (RMSE & MAE) and automatically pick the most accurate model.",
        "6.  Calculate Reorder Point (ROP):  ROP = (Predicted Daily Sales × Supplier Delivery Days) + Safety Buffer.",
        "7.  Calculate Order Quantity:  Order Qty = Predicted Need over Delivery & Review Period + Safety Buffer − Current Stock.",
        "8.  Extra Insights: Group products into ABC-XYZ priority classes and flag unusual sales spikes."
    ], top=1.86, font_size=17.5, bullet_char="", bold_prefixes=True, space_after=8)

    # SLIDE 12: ALGORITHMS / METHODOLOGY (Part 3: Tech Stack & 6 Simple Modules)
    s12 = new_slide_with_theme(
        prs, 12, "ALGORITHMS / METHODOLOGY:", NAVY_TITLE,
        notes="Our project is divided into 4 clean layers—Web Frontend, Java Spring Boot Backend, MySQL Database, and Python AI Engine—and covers all 6 core modules from our syllabus plus multi-warehouse and purchase order features."
    )
    sub12 = s12.shapes.add_textbox(Inches(1.85), Inches(1.32), Inches(10.8), Inches(0.45))
    r = sub12.text_frame.paragraphs[0].add_run(); r.text = "System Layers & Core Modules:"; r.font.name = "Times New Roman"; r.font.size = Pt(20); r.font.bold = True
    add_bullets_box(s12, [
        "Frontend: HTML5, CSS3, Bootstrap 5, JavaScript & Chart.js (11 clean web pages).",
        "Backend: Java Spring Boot 3 (secure REST APIs, login security, business rules).",
        "Database: MySQL 8.0 (12 organized tables storing users, stock, sales, forecasts & orders).",
        "AI / ML Engine: Python FastAPI using Pandas, NumPy, Scikit-learn, XGBoost & Matplotlib.",
        "6 Main Project Modules:",
        "    1.  User Login & Role Permissions (Admin, Manager, Staff)",
        "    2.  Product Catalog, Suppliers & Multi-Warehouse Management",
        "    3.  Live Sales Entry, Stock History Log & Bulk CSV Upload",
        "    4.  AI Demand Forecasting, ABC-XYZ Grouping & Spike Detection",
        "    5.  Automatic Low-Stock Alerts & 1-Click Supplier Purchase Orders",
        "    6.  Analytics Dashboard, Downloadable CSV/PDF Reports & Activity Audit Log"
    ], top=1.84, font_size=17, bullet_char="•  ", bold_prefixes=True, space_after=6)

    # SLIDE 13: HARDWARE AND SOFTWARE REQUIREMENTS
    s13 = new_slide_with_theme(
        prs, 13, "HARDWARE AND SOFTWARE REQUIREMENTS:", NAVY_TITLE,
        notes="The hardware requirements are very practical—any standard modern laptop with 8 GB RAM can run the entire backend, database, and Python AI engine smoothly. For software, we use open-source industry-standard tools: Java Spring Boot, MySQL 8, Python, Bootstrap, and Docker."
    )
    add_bullets_box(s13, [
        "Hardware Requirements:",
        "    •  Server / Developer Laptop: Intel Core i5 / Ryzen 5 (or higher), 8–16 GB RAM, 256 GB SSD.",
        "    •  User Device: Any Desktop, Laptop, or Tablet with 4 GB RAM and a modern web browser.",
        "Software Requirements:",
        "    •  Frontend: HTML5, CSS3, Bootstrap 5, JavaScript, Chart.js.",
        "    •  Backend: Java (JDK 21/23), Spring Boot 3, Maven.",
        "    •  Database: MySQL Server 8.0 & MySQL Workbench (plus H2 for quick local testing).",
        "    •  AI / ML: Python 3, FastAPI, Pandas, NumPy, Scikit-learn, XGBoost, Matplotlib.",
        "    •  Tools: VS Code, Git / GitHub, Swagger API Docs, Docker Compose."
    ], top=1.48, font_size=18.5, bullet_char="", bold_prefixes=True, space_after=9)

    # SLIDE 14: COMPARISON WITH EXISTING SYSTEMS
    s14 = new_slide_with_theme(
        prs, 14, "COMPARISON WITH EXISTING SYSTEMS :", DARK_TEXT,
        notes="Compared to traditional spreadsheets and basic inventory tools, our system adds real AI demand forecasting, dynamic reorder points, multi-warehouse stock transfers, one-click purchase orders, and role-based security—all without expensive ERP license fees."
    )
    add_styled_table(
        s14,
        ["Feature", "Traditional / Manual Systems", "SmartSupply AI (Our System)"],
        [
            ["Demand Prediction", "Manual guesswork or fixed averages", "Automatic AI prediction (tests 4 ML models & picks the best)"],
            ["Reorder Alerts", "Fixed static stock limits", "Smart dynamic alerts based on predicted sales & delivery time"],
            ["Warehouse Tracking", "Single sheet; easy to make mistakes", "Multiple warehouses with safe stock updates & transfer history"],
            ["Supplier Orders", "Manual phone calls and emails", "1-click Purchase Orders & automatic stock update on delivery"],
            ["Reports & Charts", "Plain tables hard to understand", "Visual charts, Matplotlib graphs, ABC-XYZ & spike alerts"],
            ["Security & Cost", "Weak login security or costly ERP", "Secure role-based login (Admin/Manager/Staff) & affordable"],
        ],
        [2.35, 4.15, 4.75],
        top=1.42, height=5.40, hdr_size=15, body_size=14
    )

    # SLIDE 15: EXPECTED OUTCOMES
    s15 = new_slide_with_theme(
        prs, 15, "EXPECTED OUTCOMES:", DARK_TEXT,
        notes="By completing this project, we deliver a fully working web application where staff can log sales, managers can run real AI forecasts, low-stock alerts appear automatically, and purchase orders replenish warehouse stock—all verified with automated tests."
    )
    add_bullets_box(s15, [
        "A complete, working web platform connecting Java Spring Boot, MySQL, and Python Machine Learning.",
        "Accurate future demand predictions by automatically choosing the best ML model (including XGBoost).",
        "Smart handling of newly launched products that do not yet have enough sales history.",
        "Early low-stock alerts before items finish, helping prevent lost customer sales.",
        "Faster procurement through 1-click supplier Purchase Orders and automatic stock updates upon delivery.",
        "Interactive charts, downloadable CSV/PDF reports, and role-based access for safer daily operations."
    ], top=1.52, font_size=19, space_after=13)

    # SLIDE 16: APPLICATIONS
    s16 = new_slide_with_theme(
        prs, 16, "APPLICATIONS:", DARK_TEXT,
        notes="This system is flexible and can be used across many industries—retail shops, supermarkets, distribution warehouses, online e-commerce stores, manufacturing units, and small businesses."
    )
    add_bullets_box(s16, [
        "Retail Stores & Multi-Brand Shops: Track fast-selling items and avoid empty shelves.",
        "Supermarkets & Grocery Chains: Predict weekly and festive demand to reduce spoilage and waste.",
        "Warehouses & Distribution Hubs: Manage stock across multiple locations and transfer items easily.",
        "E-Commerce Businesses: Match online order demand with real-time available stock.",
        "Manufacturing Units: Plan raw material orders based on supplier delivery times.",
        "Small & Medium Enterprises (SMEs): Replace error-prone Excel sheets with an affordable smart dashboard."
    ], top=1.52, font_size=19, space_after=13)

    # SLIDE 17: CONCLUSION
    s17 = new_slide_with_theme(
        prs, 17, "CONCLUSION:", DARK_TEXT,
        notes="In conclusion, SmartSupply AI replaces slow, error-prone manual tracking with an intelligent, automated platform. It helps businesses save money, avoid stockouts, and make confident ordering decisions backed by Machine Learning."
    )
    add_paragraph_box(s17, [
        "SmartSupply AI transforms traditional manual inventory tracking into a smart, automated, and easy-to-use supply chain management platform.",
        "By combining a secure Java Spring Boot backend, a MySQL database, a Python Machine Learning forecasting engine, and a clean web dashboard, the system helps businesses predict demand accurately, avoid sudden stockouts, reduce extra storage costs, and automate supplier reordering.",
        "Its modular design also makes it easy to expand in the future with barcode/RFID scanners, mobile apps, and cloud scaling."
    ], top=1.70, font_size=21)

    # SLIDE 18: REFERENCES (1–4)
    s18 = new_slide_with_theme(
        prs, 18, "REFERENCES:", DARK_TEXT,
        notes="These are the key IEEE and peer-reviewed research papers we studied for our literature review and system design."
    )
    add_bullets_box(s18, [
        '[1] J. Li, H. Huang, Y. Gong, L. Wang, X. Yin, and Y. Liu, “A Review of Artificial Intelligence in Inventory Management: Methods, Applications and Directions,” IJACSA, vol. 16, no. 10, 2025, doi: 10.14569/IJACSA.2025.0161090.',
        '[2] R. Bergsma, C. de Ruijt, and S. Bhulai, “A Systematic Review of Machine Learning Approaches in Inventory Control Optimization,” Operations Research Perspectives, vol. 15, 2025.',
        '[3] J. C. Gutiérrez, S. I. Polo Triana, and J. S. León Becerra, “Benefits, Challenges, and Limitations of Inventory Control Using Machine Learning Algorithms: Literature Review,” OPSEARCH, vol. 62, no. 3, pp. 1140–1172, 2025.',
        '[4] S. Bailkar, K. Shenoy, A. Bedekar, S. Bankar, and P. More, “Smart Inventory Optimization Using Machine Learning Algorithms,” in Proc. 2nd Int. Conf. IDCIoT, IEEE, 2024.'
    ], top=1.50, font_size=16.5, bullet_char="", bold_prefixes=False, space_after=14)

    # SLIDE 19: REFERENCES (5–7)
    s19 = new_slide_with_theme(prs, 19, "REFERENCES:", DARK_TEXT)
    add_bullets_box(s19, [
        '[5] S. Singh and D. S. Irene, “Inventory Management and Sales Prediction Using XGBoost,” in Proc. 3rd Int. Conf. ICAAIC, IEEE, 2024.',
        '[6] P. Kheawpeam and S. Sinthupinyo, “Multi-Channel Retail Demand Forecasting Using Machine Learning and Temporal Lag Features,” 2023.',
        '[7] M. Seyedan, F. Mafakheri, and C. Wang, “Order-Up-To-Level Inventory Optimization Model Using Time-Series Demand Forecasting with Ensemble Deep Learning,” Supply Chain Analytics, 2023.'
    ], top=1.55, font_size=17.5, bullet_char="", bold_prefixes=False, space_after=18)

    # SLIDE 20: REFERENCES (8–10)
    s20 = new_slide_with_theme(prs, 20, "REFERENCES:", DARK_TEXT)
    add_bullets_box(s20, [
        '[8] O. R. Amosu, P. Kumar, Y. M. Ogunsuji, S. Oni, and O. Faworaja, “AI-Driven Demand Forecasting: Enhancing Inventory Management and Customer Satisfaction,” WJARR, 2024.',
        '[9] P. Ramos et al., “Machine Learning for Retail Inventory Planning: A Comparative Empirical Study,” 2023.',
        '[10] A. Sharma et al., “Web-Based Smart Inventory Management System with Predictive Analytics for SMEs,” 2024.'
    ], top=1.55, font_size=17.5, bullet_char="", bold_prefixes=False, space_after=18)

    # SLIDE 21: THANK YOU
    s21 = new_slide_with_theme(
        prs, 21, None,
        notes="Thank you respected panel members for your time and feedback. We are now happy to answer any questions."
    )
    ty = s21.shapes.add_textbox(Inches(2.2), Inches(2.85), Inches(10.0), Inches(1.5))
    tp = ty.text_frame.paragraphs[0]; tp.alignment = PP_ALIGN.CENTER
    tr = tp.add_run(); tr.text = "Thank You....!!!!"
    tr.font.name = "Times New Roman"; tr.font.size = Pt(58); tr.font.color.rgb = DARK_TEXT

    prs.save(str(OUT_PPTX))
    print(f"Successfully updated simple-language PPT -> {OUT_PPTX}")


if __name__ == "__main__":
    build_presentation()
