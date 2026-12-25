"""
Generates a complete, standalone IEEE-830 Standard Software Requirements Specification (SRS)
Microsoft Word Document (.docx) formatted for ZCOER Computer Engineering Department, Pune,
aligned 100% with the implemented SmartSupply AI v2.0 project.
"""
from __future__ import annotations

from pathlib import Path
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml import parse_xml
from docx.oxml.ns import nsdecls

ROOT = Path(r"C:\Users\MAITHILI\.gemini\antigravity\scratch\smart-supply-chain")
DIAG_DIR = ROOT / "docs" / "diagrams"
OUT_SRS = ROOT / "docs" / "SmartSupply_AI_SRS_Document_ZCOER.docx"

MAROON_HEX = "7B1E1E"
MAROON_RGB = RGBColor(0x7B, 0x1E, 0x1E)
NAVY_RGB = RGBColor(0x0B, 0x2F, 0x5C)
TABLE_HEADER_HEX = "E8EEF5"


def set_cell_shading(cell, color_hex: str):
    cell._tc.get_or_add_tcPr().append(parse_xml(f'<w:shd {nsdecls("w")} w:fill="{color_hex}"/>'))


def add_bottom_border(paragraph, color_hex: str = MAROON_HEX, sz: str = "12"):
    pPr = paragraph._p.get_or_add_pPr()
    pPr.append(parse_xml(f'<w:pBdr {nsdecls("w")}><w:bottom w:val="single" w:sz="{sz}" w:space="4" w:color="{color_hex}"/></w:pBdr>'))


def add_top_border(paragraph, color_hex: str = MAROON_HEX, sz: str = "12"):
    pPr = paragraph._p.get_or_add_pPr()
    pPr.append(parse_xml(f'<w:pBdr {nsdecls("w")}><w:top w:val="single" w:sz="{sz}" w:space="4" w:color="{color_hex}"/></w:pBdr>'))


def add_page_number(run):
    for xml in (
        f'<w:fldChar {nsdecls("w")} w:fldCharType="begin"/>',
        f'<w:instrText {nsdecls("w")} xml:space="preserve"> PAGE </w:instrText>',
        f'<w:fldChar {nsdecls("w")} w:fldCharType="separate"/>',
        f'<w:fldChar {nsdecls("w")} w:fldCharType="end"/>',
    ):
        run._r.append(parse_xml(xml))


def setup_doc() -> Document:
    doc = Document()
    for section in doc.sections:
        section.page_width = Inches(8.27)
        section.page_height = Inches(11.69)
        section.top_margin = Inches(1.0)
        section.bottom_margin = Inches(1.0)
        section.right_margin = Inches(1.0)
        section.left_margin = Inches(1.25)
        section.different_first_page_header_footer = True

        hp = section.header.paragraphs[0]
        hp.alignment = WD_ALIGN_PARAGRAPH.CENTER
        hr = hp.add_run("Software Requirements Specification — AI-Powered Smart Supply Chain & Inventory Management System")
        hr.font.name = "Times New Roman"; hr.font.size = Pt(9.5); hr.font.italic = True; hr.font.color.rgb = MAROON_RGB
        add_bottom_border(hp, MAROON_HEX, "10")

        fp = section.footer.paragraphs[0]
        fp.alignment = WD_ALIGN_PARAGRAPH.LEFT
        add_top_border(fp, MAROON_HEX, "10")
        fr1 = fp.add_run("Computer Engineering Department, ZCOER, Pune\t\tPage ")
        fr1.font.name = "Times New Roman"; fr1.font.size = Pt(9.5)
        fr2 = fp.add_run()
        fr2.font.name = "Times New Roman"; fr2.font.size = Pt(9.5)
        add_page_number(fr2)

    normal = doc.styles["Normal"]
    normal.font.name = "Times New Roman"
    normal.font.size = Pt(12)
    normal.paragraph_format.line_spacing = 1.15
    normal.paragraph_format.space_after = Pt(5)
    return doc


def add_section_title(doc: Document, text: str, page_break: bool = True):
    if page_break:
        doc.add_page_break()
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(4)
    p.paragraph_format.space_after = Pt(8)
    r = p.add_run(text.upper())
    r.bold = True; r.font.name = "Times New Roman"; r.font.size = Pt(14); r.font.color.rgb = NAVY_RGB
    add_bottom_border(p, "2563EB", "8")


def add_h2(doc: Document, text: str):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(10)
    p.paragraph_format.space_after = Pt(4)
    p.paragraph_format.keep_with_next = True
    r = p.add_run(text)
    r.bold = True; r.font.name = "Times New Roman"; r.font.size = Pt(12)


def add_h3(doc: Document, text: str):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(7)
    p.paragraph_format.space_after = Pt(3)
    p.paragraph_format.keep_with_next = True
    r = p.add_run(text)
    r.bold = True; r.italic = True; r.font.name = "Times New Roman"; r.font.size = Pt(11.5)


def add_body(doc: Document, text: str):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.line_spacing = 1.15
    p.paragraph_format.space_after = Pt(5)
    r = p.add_run(text.replace("`", ""))
    r.font.name = "Times New Roman"; r.font.size = Pt(12)


def add_bullets(doc: Document, items: list[tuple[str, str]]):
    for lead, desc in items:
        p = doc.add_paragraph(style="List Bullet")
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        p.paragraph_format.line_spacing = 1.15
        p.paragraph_format.space_after = Pt(3)
        if lead:
            rl = p.add_run(lead.replace("`", "") + ": ")
            rl.bold = True; rl.font.name = "Times New Roman"; rl.font.size = Pt(11.5)
        rd = p.add_run(desc.replace("`", ""))
        rd.font.name = "Times New Roman"; rd.font.size = Pt(11.5)


def add_table(doc: Document, caption: str, headers: list[str], rows: list[list[str]], font_pt: float = 9.5):
    cp = doc.add_paragraph()
    cp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    cp.paragraph_format.space_before = Pt(8)
    cp.paragraph_format.space_after = Pt(3)
    cp.paragraph_format.keep_with_next = True
    cr = cp.add_run(caption)
    cr.bold = True; cr.font.name = "Times New Roman"; cr.font.size = Pt(11)

    t = doc.add_table(rows=1 + len(rows), cols=len(headers))
    t.style = "Table Grid"
    t.alignment = WD_TABLE_ALIGNMENT.CENTER

    for j, h in enumerate(headers):
        cell = t.rows[0].cells[j]
        set_cell_shading(cell, TABLE_HEADER_HEX)
        cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
        p = cell.paragraphs[0]; p.paragraph_format.space_after = Pt(2)
        r = p.add_run(h)
        r.bold = True; r.font.name = "Times New Roman"; r.font.size = Pt(font_pt)

    for i, row in enumerate(rows, start=1):
        for j, val in enumerate(row):
            cell = t.rows[i].cells[j]
            cell.vertical_alignment = WD_ALIGN_VERTICAL.TOP
            p = cell.paragraphs[0]; p.paragraph_format.space_after = Pt(2); p.paragraph_format.line_spacing = 1.08
            r = p.add_run(val)
            r.font.name = "Times New Roman"; r.font.size = Pt(font_pt)

    sp = doc.add_paragraph(); sp.paragraph_format.space_after = Pt(3)


def add_figure(doc: Document, img_path: Path, caption: str, width_in: float = 5.9):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(2)
    p.add_run().add_picture(str(img_path), width=Inches(width_in))

    cp = doc.add_paragraph()
    cp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    cp.paragraph_format.space_after = Pt(8)
    r = cp.add_run(caption)
    r.italic = True; r.font.name = "Times New Roman"; r.font.size = Pt(11)


def build_srs():
    doc = setup_doc()

    # =========================================================================
    # COVER / TITLE PAGE
    # =========================================================================
    for txt, sz, bold, col, sp in [
        ("ZEAL EDUCATION SOCIETY'S", 13, True, NAVY_RGB, 3),
        ("ZEAL COLLEGE OF ENGINEERING AND RESEARCH, PUNE", 14, True, NAVY_RGB, 3),
        ("DEPARTMENT OF COMPUTER ENGINEERING", 13, True, MAROON_RGB, 24),
        ("SOFTWARE REQUIREMENTS SPECIFICATION (SRS)", 18, True, NAVY_RGB, 6),
        ("(IEEE Std 830-1998 Format)", 12, False, RGBColor(0x47, 0x55, 0x69), 22),
        ("for", 12, False, RGBColor(0x33, 0x41, 0x55), 10),
        ("AI-Powered Smart Supply Chain & Inventory Management System", 16, True, MAROON_RGB, 6),
        ("(SmartSupply AI — Enterprise Version 2.0)", 12, True, NAVY_RGB, 28),
    ]:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_after = Pt(sp)
        r = p.add_run(txt)
        r.font.name = "Times New Roman"; r.font.size = Pt(sz); r.bold = bold; r.font.color.rgb = col

    add_table(doc, "Document Control & Project Metadata",
              ["Field", "Details"],
              [
                  ["Project Title", "AI-Powered Smart Supply Chain & Inventory Management System (SmartSupply AI v2.0)"],
                  ["Document Type", "Software Requirements Specification (SRS — IEEE 830 Standard)"],
                  ["Academic Year / Course", "2025–2026 | B.E. Computer Engineering (SPPU 2019 Course)"],
                  ["Institution", "Zeal College of Engineering and Research (ZCOER), Narhe, Pune"],
                  ["Prepared By", "[Student 1, Student 2, Student 3, Student 4]"],
                  ["Project Guide", "[Name of Project Guide]"],
                  ["Version & Status", "Version 2.0 — Finalized & Verified Against Implemented Codebase"],
              ], font_pt=10.5)

    add_table(doc, "Revision History",
              ["Version", "Date", "Author(s)", "Description of Changes"],
              [
                  ["1.0", "Sep 2025", "Project Team", "Initial Stage-I SRS covering 6 core functional modules and 7-table schema"],
                  ["2.0", "Mar 2026", "Project Team", "Expanded to Enterprise v2.0: 12-table schema, Multi-Warehouse, PO/GRN, XGBoost/Cold-Start, ABC-XYZ, Anomaly Detection & RTM"],
              ], font_pt=9.5)

    # =========================================================================
    # SECTION 1: INTRODUCTION
    # =========================================================================
    add_section_title(doc, "1. Introduction")

    add_h2(doc, "1.1 Purpose")
    add_body(doc,
        "This Software Requirements Specification (SRS) defines the complete functional, non-functional, "
        "interface, database, security, and machine learning requirements for the AI-Powered Smart Supply "
        "Chain & Inventory Management System (SmartSupply AI v2.0). It serves as the authoritative "
        "contract between project stakeholders, faculty reviewers, developers, and testers, ensuring exact "
        "alignment across the web frontend, Java Spring Boot 3 backend, MySQL 8.0 database, and Python "
        "FastAPI AI/ML microservice.")

    add_h2(doc, "1.2 Document Conventions")
    add_bullets(doc, [
        ("Requirement Identifiers", "Functional requirements are uniquely numbered FR-01 through FR-26; Non-functional requirements are numbered NFR-01 through NFR-16."),
        ("Priority Levels", "High (mandatory for core operation), Medium (important enterprise capability), Low (nice-to-have polish)."),
        ("Terminology", "All technical acronyms (SKU, ROP, GRN, PO, JWT, RBAC, ACID, RMSE) are defined in Appendix A."),
    ])

    add_h2(doc, "1.3 Intended Audience")
    add_body(doc,
        "This document is intended for: (1) Project Guide and SPPU External Examiners evaluating system "
        "completeness and architectural rigor; (2) Full-Stack and ML Developers implementing Spring Boot, "
        "FastAPI, and Frontend modules; (3) QA Testers authoring JUnit 5 MockMvc and Pytest verification "
        "suites; and (4) End-User Representatives (Administrators, Inventory Managers, Warehouse Staff).")

    add_h2(doc, "1.4 Project Scope")
    add_body(doc,
        "SmartSupply AI v2.0 modernizes inventory control for retail stores, distribution hubs, e-commerce "
        "operations, and Small and Medium Enterprises (SMEs) by replacing error-prone spreadsheets with an "
        "integrated predictive web platform. The scope covers: (1) stateless JWT authentication and three-tier "
        "RBAC; (2) centralized product, supplier SLA, and multi-warehouse management; (3) ACID sales "
        "processing, atomic inter-warehouse transfers, immutable stock movement ledgers, and bulk CSV ETL; "
        "(4) a Python FastAPI AI/ML microservice running a 4-model forecasting tournament (Ridge, Random "
        "Forest, Gradient Boosting, XGBoost) with Category-Prior Cold-Start fallback; (5) statistical safety "
        "stock, Dynamic Reorder Point (ROP) alerts, and 1-click Purchase Order (PO) / Goods Receipt Note "
        "(GRN) fulfillment; and (6) ABC-XYZ segmentation, Isolation Forest anomaly detection, interactive "
        "Chart.js + Matplotlib visualizations, CSV/PDF reports, and an immutable audit trail.")

    add_h2(doc, "1.5 References")
    add_bullets(doc, [
        ("[1] IEEE Std 830-1998", "IEEE Recommended Practice for Software Requirements Specifications."),
        ("[2] J. Li et al. (2025)", "A Review of Artificial Intelligence in Inventory Management: Methods, Applications and Directions, IJACSA, vol. 16, no. 10."),
        ("[3] R. Bergsma et al. (2025)", "A Systematic Review of Machine Learning Approaches in Inventory Control Optimization, Operations Research Perspectives, vol. 15."),
        ("[4] S. Singh & D. S. Irene (2024)", "Inventory Management and Sales Prediction Using XGBoost, Proc. IEEE ICAAIC 2024."),
        ("[5] M. Seyedan et al. (2023)", "Order-Up-To-Level Inventory Optimization Model Using Time-Series Demand Forecasting, Supply Chain Analytics."),
    ])

    # =========================================================================
    # SECTION 2: OVERALL DESCRIPTION
    # =========================================================================
    add_section_title(doc, "2. Overall Description")

    add_h2(doc, "2.1 Product Perspective")
    add_body(doc,
        "SmartSupply AI is a self-contained, four-tier decoupled enterprise web system designed to run "
        "either locally on Windows/Linux workstations or containerized via Docker Compose. Operational "
        "requests enter through the responsive web dashboard, pass through Spring Boot 3.4.3 REST APIs "
        "with JWT validation into MySQL 8.0, and invoke the Python FastAPI ML engine over REST whenever "
        "demand forecasting, ABC-XYZ segmentation, or anomaly scans are triggered.")
    add_figure(doc, DIAG_DIR / "fig_1_system_workflow.png",
               "Figure 1: Four-Tier System Architecture & Operational Workflow of SmartSupply AI v2.0")

    add_h2(doc, "2.2 Product Functions Summary")
    add_bullets(doc, [
        ("Role-Based Security", "JWT login, BCrypt password hashing, profile preferences, and Admin user provisioning."),
        ("Catalog & Vendor Governance", "SKU management with cost/price margins and supplier SLA vs. actual lead-time tracking."),
        ("Multi-Warehouse Stock Control", "Per-warehouse balances, capacity utilization, optimistic locking, atomic transfers, and stock ledger."),
        ("Sales POS & Bulk CSV Ingestion", "Real-time sales deduction with automatic alert checks plus CSV uploader for historical data."),
        ("AI Forecasting & Intelligence", "Chronological 4-model ML tournament, Cold-Start fallback, XAI drivers, Matplotlib PNG plots, ABC-XYZ, and Isolation Forest anomalies."),
        ("Closed-Loop Procurement", "Dynamic ROP alerting, 1-click PO creation, and GRN receiving updating stock and supplier reliability."),
        ("Reporting & Audit Compliance", "Executive KPI dashboard, CSV/PDF reports, Swagger API docs, and immutable audit trail."),
    ])

    add_h2(doc, "2.3 User Classes and Characteristics (RBAC Permission Matrix)")
    add_table(doc, "Table 1: Role-Based Access Control (RBAC) Permission Matrix",
              ["Capability / Module", "ADMIN", "MANAGER", "STAFF"],
              [
                  ["Login, Profile Preferences & Password Update", "Yes", "Yes", "Yes"],
                  ["Provision Users, Assign Roles & Activate/Deactivate", "Yes", "No", "No"],
                  ["Create / Edit Products, Suppliers & Warehouses", "Yes", "Yes", "View Only"],
                  ["Archive / Delete Products & Suppliers", "Yes", "No", "No"],
                  ["Record Daily Sales, Stock Adjustments & Transfers", "Yes", "Yes", "Yes"],
                  ["Upload Bulk Historical Sales CSV Files", "Yes", "Yes", "No"],
                  ["Run Single-SKU AI Demand Forecast & Anomaly Scan", "Yes", "Yes", "Yes"],
                  ["Run Batch Forecast All SKUs & ABC-XYZ Matrix", "Yes", "Yes", "No"],
                  ["Approve / Dismiss Alerts & Issue Purchase Orders (PO)", "Yes", "Yes", "View Only"],
                  ["Confirm Physical Goods Receipt Note (GRN)", "Yes", "Yes", "Yes"],
                  ["Download CSV / Print PDF Reports", "Yes", "Yes", "Yes"],
                  ["Inspect Immutable Enterprise Audit Trail", "Yes", "Yes", "No"],
              ], font_pt=9.5)

    add_h2(doc, "2.4 Operating Environment")
    add_bullets(doc, [
        ("Server / Host OS", "64-bit Windows 10/11, Ubuntu Linux 22.04+, or macOS; Docker Engine 24+ & Docker Compose v2."),
        ("Backend Runtime", "Java JDK 21 / 23 executing Spring Boot 3.4.3 (Apache Maven 3.9.9 via bundled mvnw.cmd)."),
        ("Database Engine", "MySQL Community Server 8.0+ (InnoDB) in production (`mysql` profile); embedded H2 2.3 in MySQL-compatibility mode (`dev` profile)."),
        ("AI / ML Runtime", "Python 3.13 (64-bit) running FastAPI 0.115, Uvicorn, Pandas 3.1, NumPy 2.5, Scikit-learn 1.10, XGBoost 3.4, and Matplotlib 3.11."),
        ("Client Browser", "Latest Google Chrome, Microsoft Edge, or Mozilla Firefox on Desktop, Laptop, or Tablet."),
    ])

    add_h2(doc, "2.5 Design and Implementation Constraints")
    add_bullets(doc, [
        ("Academic Stack Alignment", "Frontend strictly uses HTML5, CSS3, Bootstrap 5, ES6 JavaScript, and Chart.js; Backend uses Java Spring Boot; ML uses Python."),
        ("Temporal Validation Integrity", "ML training must never shuffle time-series rows; strict chronological 80/20 splitting is mandatory to prevent look-ahead data leakage."),
        ("Concurrency Protection", "Inventory mutations must prevent negative stock balances and race conditions via ACID transactions and optimistic locking."),
    ])

    add_h2(doc, "2.6 Assumptions and Dependencies")
    add_bullets(doc, [
        ("Sales History Threshold", "SKUs require at least 28 daily sales observations for supervised ML training; SKUs below 28 days automatically use Category-Prior Cold-Start Fallback."),
        ("Service Availability", "The Python FastAPI ML microservice listens on port 8001 (or Docker service hostname `ml-service:8001`) reachable by Spring Boot on port 8080."),
        ("Transaction Discipline", "Physical warehouse movements are recorded through the portal or CSV importer to keep digital and physical balances synchronized."),
    ])

    # =========================================================================
    # SECTION 3: SYSTEM FEATURES (DETAILED FUNCTIONAL REQUIREMENTS)
    # =========================================================================
    add_section_title(doc, "3. System Features & Functional Requirements")

    add_h2(doc, "3.1 Feature 1: User Authentication, JWT Security & RBAC")
    add_table(doc, "Table 2: Functional Requirements — Authentication & RBAC",
              ["ID", "Requirement Specification", "Priority"],
              [
                  ["FR-01", "The system shall authenticate users via email and password against BCrypt-hashed credentials and issue a signed stateless HMAC-SHA256 JWT token valid for 24 hours.", "High"],
                  ["FR-02", "The system shall block unauthenticated access to all /api/v1/* endpoints (except /auth/login) and return HTTP 401/403.", "High"],
                  ["FR-03", "The system shall allow authenticated users to update profile contact details, notification toggles, and change passwords after validating the current password.", "Medium"],
                  ["FR-04", "The system shall permit only ADMIN users to list all accounts, create new ADMIN/MANAGER/STAFF users, and toggle account active status.", "High"],
              ], font_pt=9.5)

    add_h2(doc, "3.2 Feature 2: Product Catalog & Supplier SLA Management")
    add_table(doc, "Table 3: Functional Requirements — Products & Suppliers",
              ["ID", "Requirement Specification", "Priority"],
              [
                  ["FR-05", "Authorized users (ADMIN/MANAGER) shall create, edit, search, filter by category, and archive (ADMIN) product records including unique SKU, unit cost, unit price, reorder level, safety stock, review period, and linked supplier.", "High"],
                  ["FR-06", "The system shall compute and display gross margin percentage, consolidated multi-warehouse stock balance, inventory valuation (unit_cost × total_stock), and ABC-XYZ classification badge per product.", "Medium"],
                  ["FR-07", "Authorized users shall create, update, search, and archive/delete supplier profiles containing supplier code, contact person, email, phone, address, and contractual SLA lead time (in days).", "High"],
                  ["FR-08", "The system shall automatically track each supplier's average actual delivery lead time and dynamic reliability score (%) whenever Purchase Orders are received.", "Medium"],
              ], font_pt=9.5)

    add_h2(doc, "3.3 Feature 3: Multi-Warehouse Network & Atomic Stock Transfers")
    add_table(doc, "Table 4: Functional Requirements — Warehouses & Transfers",
              ["ID", "Requirement Specification", "Priority"],
              [
                  ["FR-09", "The system shall support multiple regional warehouses with unique code, name, location, capacity limit, hub manager, live SKU count, total stored units, and capacity utilization percentage.", "High"],
                  ["FR-10", "Users shall execute atomic inter-warehouse stock transfers between source and destination hubs after validating sufficient available stock at the source hub.", "High"],
                  ["FR-11", "Every transfer shall write paired TRANSFER_OUT and TRANSFER_IN entries sharing a common reference code in the immutable stock_movements ledger.", "High"],
              ], font_pt=9.5)

    add_h2(doc, "3.4 Feature 4: ACID Sales Logging, Stock Ledger & Bulk CSV ETL")
    add_table(doc, "Table 5: Functional Requirements — Sales, Inventory & CSV Import",
              ["ID", "Requirement Specification", "Priority"],
              [
                  ["FR-12", "Users shall record daily sales transactions (product, warehouse, quantity, sale date, channel: STORE/ONLINE/B2B); the backend shall compute total_amount and atomically deduct warehouse inventory.", "High"],
                  ["FR-13", "The system shall reject any sale or negative adjustment that would reduce warehouse stock below zero and return a descriptive HTTP 400 error.", "High"],
                  ["FR-14", "Users shall record incoming restocks and physical audit adjustments (+/- delta); every stock change shall append an immutable row in stock_movements and trigger low-stock alert re-evaluation.", "High"],
                  ["FR-15", "ADMIN and MANAGER users shall upload bulk historical sales CSV files (sku, warehouse_code, sale_date, quantity_sold, channel) and receive a structured import summary of imported and skipped rows.", "Medium"],
              ], font_pt=9.5)

    add_h2(doc, "3.5 Feature 5: Python AI/ML Demand Forecasting & Cold-Start Engine")
    add_table(doc, "Table 6: Functional Requirements — AI/ML Forecasting Pipeline",
              ["ID", "Requirement Specification", "Priority"],
              [
                  ["FR-16", "The Python FastAPI engine shall aggregate daily SKU sales, reindex missing calendar dates with zero-fill, apply IQR outlier capping, and engineer 13 temporal features (lags D[t-1], D[t-7], D[t-14], 7d/14d rolling mean/std, weekday/weekend, trend, sin/cos day-of-year).", "High"],
                  ["FR-17", "For mature SKUs (>= 28 daily records), the engine shall split data chronologically (80% train / 20% validation), benchmark Ridge Linear Regression, Random Forest, Gradient Boosting, and XGBoost, and select the champion model with lowest RMSE.", "High"],
                  ["FR-18", "For newly introduced Cold-Start SKUs (< 28 daily records), the engine shall automatically invoke Category-Prior Bayesian Fallback using category peer velocity and flag cold_start_fallback = true.", "High"],
                  ["FR-19", "The engine shall return multi-step daily forecasts (14–90 days) with 95% confidence bounds, MAE/RMSE/MAPE/R2 comparison table, Explainable AI feature importances, and a high-DPI Matplotlib PNG plot encoded in Base64.", "High"],
              ], font_pt=9.5)
    add_figure(doc, DIAG_DIR / "fig_2_ml_forecasting_pipeline.png",
               "Figure 2: Python AI/ML Forecasting, Cold-Start Fallback & Dynamic Reorder Pipeline")

    add_h2(doc, "3.6 Feature 6: Dynamic ROP Alerts & Closed-Loop Purchase Orders (GRN)")
    add_table(doc, "Table 7: Functional Requirements — Smart Reordering & Procurement",
              ["ID", "Requirement Specification", "Priority"],
              [
                  ["FR-20", "The replenishment engine shall compute Statistical Safety Stock S_safety = max(S_base, ceil(1.645 × sigma_D × sqrt(L))), Dynamic ROP = max(ROP_static, ceil(D_hat_avg × L + S_safety)), and Recommended Order Quantity Q_reorder = max(0, ceil(D_hat_avg × (L + R) + S_safety − S_current)).", "High"],
                  ["FR-21", "Whenever total SKU stock falls at or below Dynamic ROP, the system shall automatically create or update a prioritized REORDER_ALERT (CRITICAL or HIGH) with human-readable rationale.", "High"],
                  ["FR-22", "ADMIN and MANAGER users shall convert any PENDING reorder alert into a supplier Purchase Order (PO) in one click or issue manual POs, transitioning alert status to ORDERED.", "High"],
                  ["FR-23", "Confirming physical Goods Receipt Note (GRN) on an open PO shall atomically credit destination warehouse stock, log a PO_RECEIPT ledger entry, resolve the linked alert, and update supplier actual lead time and reliability score.", "High"],
              ], font_pt=9.5)

    add_h2(doc, "3.7 Feature 7: Executive Analytics, ABC-XYZ, Anomalies & Audit Trail")
    add_table(doc, "Table 8: Functional Requirements — BI Analytics & Governance",
              ["ID", "Requirement Specification", "Priority"],
              [
                  ["FR-24", "The system shall execute ABC-XYZ multi-criteria segmentation (revenue contribution × demand coefficient of variation) via Python FastAPI, persist ABC/XYZ labels on products, and recommend tailored replenishment policies.", "Medium"],
                  ["FR-25", "The system shall scan SKU historical sales via Isolation Forest and Modified Z-Score to flag abnormal demand spikes and drops with severity tiers.", "Medium"],
                  ["FR-26", "The system shall present a live KPI dashboard, export CSV reports (inventory, sales, forecasts), support print-to-PDF layouts, and record all key mutations in an immutable audit_logs table viewable by ADMIN and MANAGER users.", "High"],
              ], font_pt=9.5)

    # =========================================================================
    # SECTION 4: EXTERNAL INTERFACE REQUIREMENTS
    # =========================================================================
    add_section_title(doc, "4. External Interface Requirements")

    add_h2(doc, "4.1 User Interfaces (11 Modular Web Views)")
    add_table(doc, "Table 9: Frontend Web Views & Role Access",
              ["Page File", "Module / Screen Title", "Accessible Roles", "Primary Interactive Features"],
              [
                  ["index.html", "Role-Based Sign In", "Public", "JWT login form + quick-fill role demo buttons"],
                  ["dashboard.html", "Executive Control Tower", "All Roles", "KPI cards, live ML health pill, 3 Chart.js graphs, low-stock table"],
                  ["products.html", "Products Catalog", "All (Edit: Admin/Mgr)", "Search/category filter, margin display, ABC-XYZ badges, CRUD modal"],
                  ["suppliers.html", "Supplier Network", "All (Edit: Admin/Mgr)", "SLA vs actual lead time, reliability bars, vendor CRUD"],
                  ["warehouses.html", "Multi-Warehouse Hub", "All (Add: Admin/Mgr)", "Capacity utilization cards, atomic transfer modal, ledger"],
                  ["inventory.html", "Inventory & Ledger", "All Roles", "Warehouse/status filters, Dynamic ROP buffer, stock adjustment"],
                  ["sales.html", "Sales & CSV Import", "All (CSV: Admin/Mgr)", "Live POS sale entry, bulk CSV uploader, searchable history"],
                  ["demand-prediction.html", "AI Demand Forecast Hub", "All (Batch/ABC: Admin/Mgr)", "4-model table, Chart.js + Matplotlib PNG, XAI chart, ABC-XYZ & Anomalies"],
                  ["recommendations.html", "Reorders & Purchase Orders", "All (PO: Admin/Mgr)", "Alert queue, 1-click Issue PO, PO table & Receive GRN"],
                  ["reports.html", "Reports & Audit Trail", "All (Audit: Admin/Mgr)", "CSV downloads (Inventory/Sales/Forecasts), Print PDF, Audit logs"],
                  ["profile.html", "Profile & User RBAC", "All (Users: Admin Only)", "Profile prefs, BCrypt password update, Admin user provisioning"],
              ], font_pt=8.5)

    add_h2(doc, "4.2 Hardware Interfaces")
    add_body(doc,
        "No proprietary hardware is mandated for v2.0. The system operates on standard x86-64/ARM64 "
        "workstations and servers (minimum 4 GB RAM, recommended 8–16 GB RAM, 256 GB SSD) connected via "
        "standard TCP/IP LAN or internet interfaces. The RESTful backend architecture is hardware-ready "
        "for future USB/Bluetooth barcode scanners and MQTT IoT/RFID warehouse gateways.")

    add_h2(doc, "4.3 Software & RESTful API Interfaces")
    add_table(doc, "Table 10: Cross-Tier REST API Contract Summary",
              ["Service", "Endpoint Pattern", "Method(s)", "Data Format & Purpose"],
              [
                  ["Spring Boot (:8080)", "/api/v1/auth/*, /api/v1/users/*", "GET, POST, PUT", "JSON — JWT Login, Profile, Password, Admin RBAC"],
                  ["Spring Boot (:8080)", "/api/v1/products/*, /api/v1/suppliers/*", "GET, POST, PUT, DELETE", "JSON — Master Catalog & Vendor CRUD"],
                  ["Spring Boot (:8080)", "/api/v1/warehouses, /warehouses/transfer", "GET, POST", "JSON — Hub Stats & Atomic Stock Transfers"],
                  ["Spring Boot (:8080)", "/api/v1/inventory/*, /api/v1/sales/*", "GET, POST", "JSON & Multipart CSV — Stock Adjustments, POS & ETL"],
                  ["Spring Boot (:8080)", "/api/v1/forecasts/*, /api/v1/alerts/*", "GET, POST, PUT", "JSON — Forecast Orchestration & Alert Lifecycle"],
                  ["Spring Boot (:8080)", "/api/v1/purchase-orders/*, /reports/*", "GET, POST, PUT", "JSON & text/csv — PO/GRN, Dashboard, CSV & Audit"],
                  ["FastAPI ML (:8001)", "/health, /api/ml/forecast, /forecast/batch", "GET, POST", "JSON — 4-Model Tournament, Cold-Start, ROP & PNG"],
                  ["FastAPI ML (:8001)", "/api/ml/analytics/abc-xyz, /anomalies", "POST", "JSON — ABC-XYZ Segmentation & Isolation Forest"],
              ], font_pt=8.8)

    add_h2(doc, "4.4 Communications Interfaces")
    add_body(doc,
        "All client-to-backend and backend-to-ML interactions use HTTP/1.1 or HTTPS over TCP/IP with "
        "UTF-8 JSON payloads (`application/json`), `Authorization: Bearer <JWT>` headers for secured "
        "routes, `multipart/form-data` for CSV uploads, and `text/csv` attachment streams for exports. "
        "Interactive OpenAPI 3 documentation is exposed at `/swagger-ui.html` (Spring Boot) and `/docs` (FastAPI).")

    # =========================================================================
    # SECTION 5: DATABASE & DATA MODELING REQUIREMENTS
    # =========================================================================
    add_section_title(doc, "5. Database & Data Modeling Requirements")

    add_h2(doc, "5.1 Relational Schema (12 Normalized Tables)")
    add_body(doc,
        "The persistent data tier uses MySQL 8.0 InnoDB with 12 normalized tables enforcing referential "
        "integrity via foreign keys: `users`, `warehouses`, `suppliers`, `products`, `inventory`, "
        "`stock_movements`, `sales`, `demand_forecasts`, `reorder_alerts`, `purchase_orders`, "
        "`purchase_order_items`, and `audit_logs`. Unique composite constraint `uk_inventory_product_warehouse` "
        "prevents duplicate warehouse-product rows.")
    add_figure(doc, DIAG_DIR / "fig_3_aligned_enterprise_erd.png",
               "Figure 3: Normalized 12-Table MySQL 8.0 Entity Relationship Diagram", width_in=6.05)

    add_h2(doc, "5.2 Indexing, Concurrency & Backup Requirements")
    add_bullets(doc, [
        ("Query Indexing", "B-Tree indexes on `sales(product_id, sale_date)`, `inventory(product_id)`, `inventory(warehouse_id)`, `demand_forecasts(product_id, generated_at)`, `reorder_alerts(status)`, and `audit_logs(entity_type, created_at)`."),
        ("Concurrency Control", "JPA `@Version` optimistic locking on `inventory` combined with Spring `@Transactional` ACID boundaries prevents lost updates under simultaneous sales."),
        ("Backup & Portability", "Supports periodic `mysqldump` backups in MySQL 8.0 production deployments and automatic schema/seed initialization for zero-config evaluation."),
    ])

    # =========================================================================
    # SECTION 6: NON-FUNCTIONAL REQUIREMENTS
    # =========================================================================
    add_section_title(doc, "6. Non-Functional Requirements")

    add_table(doc, "Table 11: Non-Functional Requirements Specification (NFR-01 to NFR-16)",
              ["ID", "Category", "Requirement Specification"],
              [
                  ["NFR-01", "Performance", "Standard CRUD API requests (products, suppliers, inventory, sales) shall complete within 1 second under normal load."],
                  ["NFR-02", "Performance", "Executive dashboard KPI aggregation across 2,000+ sales rows shall respond within 1.5 seconds."],
                  ["NFR-03", "Performance", "Single-SKU 4-model ML training, forecasting, and Matplotlib PNG generation shall complete within 3–5 seconds."],
                  ["NFR-04", "Performance", "Bulk CSV ingestion of 4,000+ historical rows shall complete reliably within 10 seconds inside a batch transaction."],
                  ["NFR-05", "Safety / Integrity", "All stock deductions, transfers, and GRN receipts shall obey ACID atomicity; partial updates must roll back cleanly."],
                  ["NFR-06", "Safety / Integrity", "Inventory balances shall never become negative; invalid deductions must be rejected with clear error messages."],
                  ["NFR-07", "Safety / Integrity", "Every stock balance mutation shall be recorded in the append-only stock_movements ledger for full traceability."],
                  ["NFR-08", "Safety / Integrity", "Cold-Start forecasts (<28 days history) shall be visibly badged in the UI so managers distinguish prior estimates from full ML forecasts."],
                  ["NFR-09", "Security", "Passwords shall never be stored in plaintext; all credentials must use salted BCrypt hashing."],
                  ["NFR-10", "Security", "API sessions shall use stateless HMAC-SHA256 signed JWT tokens verified on every request via JwtAuthFilter."],
                  ["NFR-11", "Security", "All database queries shall use Spring Data JPA parameterized bindings to eliminate SQL injection vectors."],
                  ["NFR-12", "Security", "Role restrictions (ADMIN, MANAGER, STAFF) shall be enforced server-side via @PreAuthorize independent of frontend hiding."],
                  ["NFR-13", "Scalability", "Decoupling Spring Boot from Python FastAPI shall allow independent horizontal scaling of compute-heavy ML workers."],
                  ["NFR-14", "Portability", "The entire 4-tier stack shall deploy identically across Windows, Linux, and macOS via docker-compose.yml."],
                  ["NFR-15", "Maintainability", "Codebase shall follow strict layered packaging (config, entity, repository, service, controller) with OpenAPI docs."],
                  ["NFR-16", "Reliability", "Critical backend and ML logic shall be protected by automated JUnit 5 MockMvc and Pytest regression test suites."],
              ], font_pt=9.0)

    # =========================================================================
    # SECTION 7: SDLC & REQUIREMENTS TRACEABILITY MATRIX
    # =========================================================================
    add_section_title(doc, "7. SDLC Model & Requirements Traceability Matrix (RTM)")

    add_h2(doc, "7.1 Agile Scrum Development Model")
    add_body(doc,
        "Agile Scrum with incremental sprints was applied to synchronize relational backend engineering "
        "with iterative ML feature tuning and model validation. Each sprint concluded with executable "
        "software verification: Sprint 1 (Schema & Seed Data), Sprint 2 (JWT Auth & Master CRUD), "
        "Sprint 3 (Multi-Warehouse, Sales & Bulk CSV), Sprint 4 (FastAPI ML Tournament, Cold-Start & "
        "ROP Engine), Sprint 5 (Closed-Loop PO/GRN & 11-Page Frontend), and Sprint 6 (Pytest, JUnit 5 "
        "MockMvc, Live E2E Probe & Docker Compose).")

    add_h2(doc, "7.2 Requirements Traceability Matrix (RTM)")
    add_table(doc, "Table 12: End-to-End Requirements Traceability Matrix (SRS -> Implementation -> Verification)",
              ["Req IDs", "Module", "Backend / ML Implementation", "Frontend View", "Verification Test & Result"],
              [
                  ["FR-01–04", "Auth & RBAC", "JwtService, SecurityConfig, AuthController", "index.html, profile.html", "JUnit testRbacEnforcementAndDashboard — PASS"],
                  ["FR-05–08", "Catalog & Vendors", "ProductController, SupplierController", "products.html, suppliers.html", "Live E2E & MockMvc Seed/CRUD — PASS"],
                  ["FR-09–11", "Multi-Warehouse", "WarehouseService, WarehouseController", "warehouses.html", "JUnit testSaleDeductsStockAndWarehouseTransfer — PASS"],
                  ["FR-12–15", "Sales & CSV ETL", "SalesService, InventoryService", "sales.html, inventory.html", "JUnit Sale Test + 4,380-row CSV Generator — PASS"],
                  ["FR-16–19", "AI/ML Forecasting", "forecaster.py, preprocessing.py, visualizer.py", "demand-prediction.html", "Pytest 5/5 + Live E2E (XGBoost RMSE 5.303, Cold-Start) — PASS"],
                  ["FR-20–23", "ROP Alerts & PO/GRN", "reorder_engine.py, ProcurementService", "recommendations.html", "Pytest ROP Math + JUnit testAlertToPoAndGrnLifecycle — PASS"],
                  ["FR-24–26", "BI, Anomalies & Audit", "analytics_engine.py, DashboardReportService", "dashboard.html, reports.html", "Live E2E (ABC-XYZ 14 SKUs, Isolation Forest 2,160 pts) — PASS"],
              ], font_pt=8.5)

    # =========================================================================
    # APPENDIX A: GLOSSARY
    # =========================================================================
    add_section_title(doc, "Appendix A: Glossary & Abbreviations")
    add_table(doc, "Table 13: Glossary of Technical & Domain Terms",
              ["Term / Acronym", "Definition"],
              [
                  ["SKU", "Stock Keeping Unit — unique alphanumeric code identifying a specific catalog product."],
                  ["ROP", "Reorder Point — inventory threshold at or below which a replenishment order must be triggered."],
                  ["GRN", "Goods Receipt Note — formal confirmation that ordered supplier goods physically arrived at a warehouse."],
                  ["PO", "Purchase Order — commercial replenishment order issued by a Manager/Admin to a Supplier."],
                  ["Cold-Start SKU", "A newly launched product lacking sufficient historical sales (<28 days) to train supervised ML models."],
                  ["ABC-XYZ", "Two-dimensional SKU classification combining Revenue share (A/B/C) with Demand volatility CV (X/Y/Z)."],
                  ["JWT / RBAC", "JSON Web Token / Role-Based Access Control enforcing stateless role-gated API permissions."],
                  ["ACID", "Atomicity, Consistency, Isolation, Durability — transactional guarantee of MySQL InnoDB."],
                  ["RMSE / MAE / MAPE", "Root Mean Squared Error, Mean Absolute Error, and Mean Absolute Percentage Error used to score ML accuracy."],
                  ["XAI", "Explainable AI — feature importance weights explaining which temporal factors drove a demand forecast."],
              ], font_pt=9.5)

    doc.save(str(OUT_SRS))
    print(f"Successfully generated IEEE-830 SRS Word Document -> {OUT_SRS}")


if __name__ == "__main__":
    build_srs()
