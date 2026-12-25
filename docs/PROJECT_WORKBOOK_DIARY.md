# ZCOER Project Work Book (Weekly Diary) — Complete Fill-In Guide
**Academic Year:** 2025–2026 | **Department:** Computer Engineering (SPPU 2019 Course)  
**Project Title:** AI-Powered Smart Supply Chain & Inventory Management System

> [!TIP]
> **How to fill your physical Work Book cleanly:**
> - Each entry below is mapped **1-to-1 to the exact page number** in your 47-page ZCOER Project Work Book PDF.
> - **Dates:** Suggested week ranges are provided for Academic Year 2025–26 (Semester I: Jul–Nov 2025; Semester II: Jan–May 2026). Adjust the exact dates to match your department's weekly project lab / guide meeting timetable.
> - **Length:** Every "Work done by Students" and "Agenda for next meeting" block is sized to fit neatly onto the dotted lines on Pages 10–45.

---

## Page 2 — Project Details
- **Academic Year:** `2025-26`
- **Department:** `Computer Engineering`
- **Group/Project ID:** *(Enter your allotted group ID)*
- **Name of Project Guide:** *(Enter your allotted faculty guide's name)*
- **Project Title:** `AI-Powered Smart Supply Chain & Inventory Management System`
- **Broad Area of the Project:** `Artificial Intelligence, Machine Learning & Enterprise Full-Stack Web Engineering (Predictive Supply Chain & Inventory Analytics)`

## Page 7 — Undertaking by Students
- **Project Entitled:** `"AI-Powered Smart Supply Chain & Inventory Management System"`

## Page 8 — Schedule of Project Work (Suggested Reference Dates)
*(Verify exact dates with your department notice before writing in pen.)*

| Semester | Sr. No. | Activity | Suggested Timeline |
| :--- | :---: | :--- | :--- |
| **Sem I** | 1–2 | Registration of Project groups & Submission of Project Synopsis | Jul 2025 (Weeks 2–4) |
| **Sem I** | 3–5 | Title presentation, Guide allotment & Final Synopsis submission | Aug 2025 (Weeks 1–3) |
| **Sem I** | 6 | First progress presentation (Review I) | Sep 2025 (Week 2) |
| **Sem I** | 7 | Second progress presentation (Review II) | Oct 2025 (Week 2) |
| **Sem I** | 8–9 | Submission of Partial Project Report & SPPU Stage-I Exam | Nov 2025 (As per SPPU) |
| **Sem II** | 1 | Third progress presentation (Review III — Design & Development) | Feb 2026 (Week 3) |
| **Sem II** | 2 | Fourth progress presentation (Review IV — Testing & Validation) | Apr 2026 (Week 1) |
| **Sem II** | 3–4 | Submission of Final Report & Work Book; SPPU Stage-II Exam | Apr–May 2026 (As per SPPU) |

---

# SEMESTER I — PROJECT WORK STAGE I (Pages 10–26)
*Covers: Problem Formulation, Literature Survey (12 papers), SRS, DFD, ERD, UML Diagrams, Static UI Prototype, Reviews I & II, and Stage-I Report.*

---

### Page 10 — Week 1 (Suggested: Jul 2025, Week 3)
- **Work done by Students:**
  - Formed the final-year project team and brainstormed real-world problem statements across retail, logistics, and enterprise automation.
  - Identified operational pain points in traditional spreadsheet-based inventory tracking (stockouts, overstocking, manual errors, and static thresholds).
  - Explored domain feasibility of combining predictive Machine Learning with a web-based inventory management platform.
- **Agenda for next meeting:**
  - Shortlist 2–3 focused project titles and draft the initial project synopsis for guide review.

### Page 11 — Week 2 (Suggested: Jul 2025, Week 4)
- **Work done by Students:**
  - Finalized the problem definition and proposed the title *"AI-Powered Smart Supply Chain & Inventory Management System"*.
  - Prepared the preliminary project synopsis outlining motivation, objectives, target SME/warehouse scope, and high-level technology stack.
  - Collected initial IEEE/Scopus research papers on AI-driven inventory control and retail demand forecasting.
- **Agenda for next meeting:**
  - Present the synopsis to the department approval panel and incorporate faculty feedback.

### Page 12 — Week 3 (Suggested: Aug 2025, Week 1)
- **Work done by Students:**
  - Delivered the project title finalization presentation and obtained formal project title approval and guide allotment.
  - Defined clear team role distribution across Backend Engineering (Java Spring Boot), Database Design (MySQL), AI/ML Forecasting (Python), and Frontend Dashboard (HTML5/Bootstrap/JS).
  - Updated and submitted the finalized synopsis incorporating panel suggestions.
- **Agenda for next meeting:**
  - Begin systematic literature survey of recent peer-reviewed papers (2023–2026) and identify research gaps.

### Page 13 — Week 4 (Suggested: Aug 2025, Week 2)
- **Work done by Students:**
  - Studied systematic literature reviews on AI and ML in inventory control (Li et al., 2025; Bergsma et al., 2025; Gutiérrez et al., 2025).
  - Analyzed how supervised ML and hybrid predictive-prescriptive pipelines outperform classical moving averages under volatile demand.
  - Documented key deployment gaps: offline ML scripts disconnected from live transactional databases and high cost of enterprise ERP suites.
- **Agenda for next meeting:**
  - Review applied ML forecasting papers (XGBoost, Random Forest, lag features, order-up-to replenishment policies).

### Page 14 — Week 5 (Suggested: Aug 2025, Week 3)
- **Work done by Students:**
  - Reviewed applied forecasting literature: Bailkar et al. (2024), Singh & Irene (2024) on XGBoost, Kheawpeam & Sinthupinyo (2023) on temporal lag features, and Seyedan et al. (2023) on order-up-to replenishment.
  - Reviewed SME dashboard and decision-support studies (Amosu et al., 2024; Ramos et al., 2023; Sharma et al., 2024).
  - Compiled the structured 12-paper Literature Review comparative table highlighting methodologies and limitations.
- **Agenda for next meeting:**
  - Define Software Requirements Specification (SRS): project scope, user roles, and functional modules.

### Page 15 — Week 6 (Suggested: Aug 2025, Week 4)
- **Work done by Students:**
  - Drafted the SRS (Chapter 3) detailing three role-based user classes: System Administrator, Inventory/Supply Chain Manager, and Warehouse/Store Staff.
  - Defined the 6 core functional modules: Authentication & RBAC, Product & Supplier Management, Sales & Stock Tracking, AI/ML Demand Forecasting, Low-Stock & Reorder Recommendations, and Analytics Dashboard.
  - Specified non-functional requirements (ACID compliance, BCrypt security, sub-2s CRUD latency, decoupled ML scalability).
- **Agenda for next meeting:**
  - Finalize hardware/software specifications, SDLC methodology, and prepare slides for Project Review I.

### Page 16 — Week 7 (Suggested: Sep 2025, Week 1)
- **Work done by Students:**
  - Selected Agile Scrum SDLC with iterative two-week sprints to balance structured backend engineering with experimental ML tuning.
  - Documented software and hardware requirements (Java JDK 17+/21, Spring Boot 3.x, MySQL 8.0, Python 3.9+, Pandas, NumPy, Scikit-learn, Matplotlib, Bootstrap 5, Chart.js).
  - Prepared and rehearsed the Project Review I presentation covering Problem Statement, Objectives, and Literature Survey.
- **Agenda for next meeting:**
  - Present Project Review I before the expert panel and record panel suggestions.

### Page 17 — Week 8 (Suggested: Sep 2025, Week 2 — *Review I*)
- **Work done by Students:**
  - Presented **Project Review I** to the guide and department expert panel covering motivation, literature survey, research gaps, and feasibility.
  - Received constructive panel feedback recommending dynamic safety stock calculation, multi-warehouse scalability, and cold-start handling for new SKUs.
  - Logged Review I feedback and updated the implementation plan to include enterprise scalability features.
- **Agenda for next meeting:**
  - Design the multi-tier system architecture and mathematical formulation for Dynamic Reorder Point (ROP) and Reorder Quantity.

### Page 18 — Week 9 (Suggested: Sep 2025, Week 3)
- **Work done by Students:**
  - Designed the decoupled 4-tier System Architecture connecting the Web Frontend, Java Spring Boot REST API server, MySQL 8.0 database, and Python AI/ML engine.
  - Formulated the mathematical replenishment equations: $\text{ROP} = (\hat{D}_{\text{avg}} \times L) + S_{\text{safety}}$ and $Q_{\text{reorder}} = \max(0, \lceil \hat{D}_{\text{avg}} \times (L + R) + S_{\text{safety}} - S_{\text{current}} \rceil)$.
  - Created Level 0 (Context) and Level 1 Data Flow Diagrams (DFDs) decomposing the system into 5 core processes and 2 data stores.
- **Agenda for next meeting:**
  - Design the normalized relational Entity Relationship Diagram (ERD) and database indexing strategy.

### Page 19 — Week 10 (Suggested: Sep 2025, Week 4)
- **Work done by Students:**
  - Designed the normalized MySQL 8.0 ERD across core entities (`USERS`, `SUPPLIERS`, `PRODUCTS`, `INVENTORY`, `SALES`, `DEMAND_FORECASTS`, `REORDER_ALERTS`) with foreign-key referential integrity.
  - Planned composite database indexes on `product_id`, `supplier_id`, and `sale_date` to accelerate time-series aggregation queries.
  - Planned extensibility hooks for multi-warehouse inventory, immutable stock movement ledgers, and purchase orders in Stage II.
- **Agenda for next meeting:**
  - Create UML behavioral and structural diagrams (Use Case, Class, and Sequence diagrams).

### Page 20 — Week 11 (Suggested: Oct 2025, Week 1)
- **Work done by Students:**
  - Designed the UML Use Case Diagram defining actor permissions for Admin/Manager and Staff alongside external MySQL and Python ML modules.
  - Constructed the UML Class Diagram encapsulating domain attributes and methods (`User`, `Supplier`, `Product`, `SalesRecord`, `DemandForecaster`, `InventoryNotification`).
  - Modeled the 20-step UML Sequence Diagram illustrating end-to-end runtime flow from login and sale recording to ML demand forecasting and conditional low-stock alerts.
- **Agenda for next meeting:**
  - Build static UI wireframes/prototype pages and prepare for Project Review II.

### Page 21 — Week 12 (Suggested: Oct 2025, Week 2 — *Review II*)
- **Work done by Students:**
  - Developed initial HTML5/CSS3/Bootstrap 5/Chart.js frontend prototype views (Login, Dashboard, Products, Suppliers, Inventory, Sales, Demand Prediction, Recommendations, Reports, Profile).
  - Presented **Project Review II** covering SRS, feasibility, DFD, ERD, UML diagrams, and UI mockups before the review panel.
  - Confirmed system design approval and gathered suggestions for Stage-I documentation and Stage-II architecture.
- **Agenda for next meeting:**
  - Perform comparative analysis against traditional systems, identify system limitations, and draft Chapters 5–7 of the Stage-I report.

### Page 22 — Week 13 (Suggested: Oct 2025, Week 3)
- **Work done by Students:**
  - Documented Comparative Analysis (Table 5.1) contrasting manual/static inventory methods against ML-driven dynamic ROP and proactive alerting.
  - Analyzed system limitations (Cold-Start problem for new SKUs and unforeseen external shocks) and designed mitigation strategies (category-prior fallback and anomaly detection).
  - Documented domain applications (Retail, Supermarkets, Warehouses, E-Commerce, Manufacturing, SMEs) and Future Work roadmap.
- **Agenda for next meeting:**
  - Configure development workstations (JDK, MySQL Server 8.0, Python 3.x, VS Code/IDE, Git) for Stage-II readiness.

### Page 23 — Week 14 (Suggested: Oct 2025, Week 4)
- **Work done by Students:**
  - Installed and verified local development environments: Java JDK 21/23, Python 3.13, MySQL Server 8.0, MySQL Workbench, Docker Desktop, and Git.
  - Tested basic Python time-series preprocessing (Pandas date reindexing and lag feature creation) on sample synthetic retail sales data.
  - Verified REST API communication patterns between Java Spring Boot and Python FastAPI.
- **Agenda for next meeting:**
  - Compile the complete Stage-I Partial Project Report strictly adhering to ZCOER formatting guidelines.

### Page 24 — Week 15 (Suggested: Nov 2025, Week 1)
- **Work done by Students:**
  - Compiled all chapters (Chapters 1–7) of the Stage-I Project Report including literature survey table, SRS, system architecture, DFDs, ERD, and UML diagrams.
  - Formatted margins, Times New Roman typography, captions, headers, and footers as per ZCOER guidelines (Page 47).
  - Submitted draft Stage-I report to the project guide for proofreading and review.
- **Agenda for next meeting:**
  - Incorporate guide corrections, finalize IEEE references, and bind the Stage-I report.

### Page 25 — Week 16 (Suggested: Nov 2025, Week 2)
- **Work done by Students:**
  - Reviewed and corrected formatting, diagrams, and technical descriptions in the Stage-I report based on guide feedback.
  - Prepared final Stage-I examination presentation deck summarizing design blueprints and Stage-II sprint roadmap.
  - Submitted signed Stage-I Partial Project Report and got Semester-I Work Book entries verified by the guide.
- **Agenda for next meeting:**
  - Appear for SPPU Project Work Stage-I Examination and finalize Semester-II development kickoff plan.

### Page 26 — Week 17 (Suggested: Nov 2025, Week 3 — *Stage-I Exam Wrap-Up*)
- **Work done by Students:**
  - Successfully completed the **SPPU Project Work Stage-I Presentation & Examination**.
  - Consolidated external examiner recommendations: upgrade single-table prototype into a large-scale multi-warehouse platform with real XGBoost/Scikit-learn benchmarking and closed-loop Purchase Orders.
  - Finalized the Semester-II modular repository architecture (`backend-spring`, `ml-service-python`, `frontend`, `database`, `docker-compose.yml`).
- **Agenda for next meeting (Semester II Kickoff):**
  - Initialize the production Git repository, MySQL 8.0 enterprise schema, and realistic historical dataset generator.

---

# SEMESTER II — PROJECT WORK STAGE II (Pages 27–45)
*Covers: Enterprise Database Schema, Python FastAPI AI/ML Microservice, Java Spring Boot 3 Backend, Full RBAC Frontend Integration, Reviews III & IV, Automated Testing, Docker Deployment, and Final Report.*

---

### Page 27 — Week 18 (Suggested: Jan 2026, Week 1)
- **Work done by Students:**
  - Kicked off Semester II implementation by scaffolding the multi-tier repository (`database/`, `backend-spring/`, `ml-service-python/`, `frontend/`).
  - Implemented the production MySQL 8.0 InnoDB schema (`database/schema.sql`) across 12 normalized tables, adding `warehouses`, `stock_movements`, `purchase_orders`, `purchase_order_items`, and `audit_logs` alongside the 7 Stage-I core entities.
  - Configured primary/foreign keys, unique constraints (`uk_inventory_product_warehouse`), and composite indexes on `product_id`, `supplier_id`, and `sale_date`.
- **Agenda for next meeting:**
  - Build the synthetic large-scale historical sales data generator and bootstrap the Spring Boot 3 Maven project.

### Page 28 — Week 19 (Suggested: Jan 2026, Week 2)
- **Work done by Students:**
  - Developed `database/seed_generator.py` generating multi-SKU historical sales CSV datasets (4,380+ rows) with weekly seasonality, annual festive surges, upward trends, and injected demand anomalies.
  - Initialized the Java Spring Boot 3.4.3 backend (`pom.xml` + Maven Wrapper `mvnw.cmd`) with dual database profiles (`mysql` for MySQL 8.0 and `dev` H2 MySQL-mode for rapid testing).
  - Implemented all 12 JPA entity classes including `@Version` optimistic locking on `Inventory` to guarantee concurrency safety.
- **Agenda for next meeting:**
  - Implement Module 1 (JWT Authentication, BCrypt password hashing, and Role-Based Access Control).

### Page 29 — Week 20 (Suggested: Jan 2026, Week 3)
- **Work done by Students:**
  - Built **Module 1 (Authentication & RBAC)**: `JwtService`, `JwtAuthFilter`, `SecurityConfig`, `AuthService`, and `AuthController`.
  - Enforced BCrypt password hashing, stateless HMAC-SHA256 JWT tokens, and method-level `@PreAuthorize` guards for `ADMIN`, `MANAGER`, and `STAFF` roles.
  - Implemented Admin-only user provisioning/role-management endpoints (`/api/v1/users`) and integrated OpenAPI/Swagger UI (`/swagger-ui.html`) plus `GlobalExceptionHandler`.
- **Agenda for next meeting:**
  - Implement Module 2 (Product Catalog, Supplier Master) and Multi-Warehouse management APIs.

### Page 30 — Week 21 (Suggested: Jan 2026, Week 4)
- **Work done by Students:**
  - Implemented **Module 2**: `SupplierService`/`SupplierController` (tracking SLA lead times, actual delivery lead times, and reliability scores) and `ProductService`/`ProductController` (SKU CRUD, unit cost/price margin tracking, reorder levels, safety stock, and ABC-XYZ tags).
  - Implemented the **Multi-Warehouse Module** (`WarehouseService`/`WarehouseController`) with capacity utilization metrics and atomic inter-warehouse stock transfers (`TRANSFER_OUT` + `TRANSFER_IN`).
  - Added immutable `AuditService` logging every administrative and operational action to `audit_logs`.
- **Agenda for next meeting:**
  - Implement Module 3 (Inventory Control, Stock Movement Ledger, Live Sales, and Bulk CSV Ingestion).

### Page 31 — Week 22 (Suggested: Feb 2026, Week 1)
- **Work done by Students:**
  - Implemented **Module 3**: `InventoryService` (multi-warehouse balances, stock-in/audit adjustments, immutable `stock_movements` ledger, and automated low-stock evaluation).
  - Built `SalesService` and `SalesController` providing ACID-transactional sale recording (auto-deducting warehouse stock and triggering low-stock alerts) and a **Bulk CSV Historical Importer** (`POST /api/v1/sales/import-csv`).
  - Built `DataSeeder` to automatically populate 3 regional warehouses, 6 suppliers, 14 SKUs (including 2 cold-start SKUs), and 2,171 realistic 180-day sales records.
- **Agenda for next meeting:**
  - Build the Python FastAPI AI/ML microservice preprocessing and multi-model forecasting engine.

### Page 32 — Week 23 (Suggested: Feb 2026, Week 2)
- **Work done by Students:**
  - Built the decoupled **Python FastAPI AI/ML Microservice** (`ml-service-python/`): strict Pydantic schemas (`schemas.py`) and Pandas/NumPy data pipeline (`preprocessing.py`).
  - Implemented continuous daily date reindexing, missing-date zero-filling, IQR outlier winsorization, and 13 engineered features (`lag_1`, `lag_7`, `lag_14`, 7d/14d rolling mean/std, weekday/weekend flags, cyclical `sin/cos` day-of-year, and trend index).
  - Implemented `forecaster.py` featuring a strict chronological 80/20 validation split and a **4-Model Tournament** benchmarking Ridge Linear Regression, Random Forest, Gradient Boosting, and **XGBoost Regressor**.
- **Agenda for next meeting:**
  - Complete Dynamic ROP engine, Cold-Start Fallback, ABC-XYZ/Anomaly analytics, and prepare for Project Review III.

### Page 33 — Week 24 (Suggested: Feb 2026, Week 3 — *Review III*)
- **Work done by Students:**
  - Implemented `reorder_engine.py` computing statistical safety stock ($S_{\text{safety}} = \max(\text{base}, \lceil 1.645 \cdot \sigma_D \cdot \sqrt{L} \rceil)$), Dynamic ROP, $Q_{\text{reorder}}$, stock-cover days, and alert priority (`CRITICAL`/`HIGH`/`MEDIUM`).
  - Implemented **Category-Prior Cold-Start Fallback** for new SKUs (<28 days history), **ABC-XYZ Segmentation**, **Isolation Forest Anomaly Detection** (`analytics_engine.py`), and high-DPI **Matplotlib** PNG chart rendering (`visualizer.py`).
  - Presented **Project Review III** demonstrating live backend REST APIs, database schema, and Python ML forecasting engine to the panel.
- **Agenda for next meeting:**
  - Integrate Spring Boot `ForecastService` with Python FastAPI and implement Closed-Loop Procurement (Purchase Orders & GRN).

### Page 34 — Week 25 (Suggested: Feb 2026, Week 4)
- **Work done by Students:**
  - Built `MlClientService`, `ForecastService`, and `ForecastController` in Spring Boot to invoke Python FastAPI (`/api/ml/forecast`, `/abc-xyz`, `/anomalies`), persist `DemandForecast` records with metrics/XAI drivers, and automatically upsert `ReorderAlert` records.
  - Added batch forecasting (`POST /api/v1/forecasts/run-all`) enabling Managers/Admins to retrain and forecast the entire product catalog in one operation.
  - Verified live cross-service REST communication between Java Spring Boot (`:8080`) and Python FastAPI (`:8001`).
- **Agenda for next meeting:**
  - Implement Module 5 Closed-Loop Procurement (Purchase Orders & Goods Receipt Note workflow) and Module 6 Reporting APIs.

### Page 35 — Week 26 (Suggested: Mar 2026, Week 1)
- **Work done by Students:**
  - Built `ProcurementService` and `ProcurementController` supporting Reorder Alert review, **1-click Alert-to-Purchase-Order conversion**, manual PO issuance, and **Goods Receipt Note (GRN)** processing.
  - Verified that confirming GRN atomically credits destination warehouse stock, logs a `PO_RECEIPT` movement, resolves the linked alert, and recalculates supplier actual lead time and reliability score.
  - Implemented `DashboardReportService` exposing consolidated KPIs, 6-month revenue/category analytics, and CSV export endpoints (`inventory.csv`, `sales.csv`, `forecasts.csv`).
- **Agenda for next meeting:**
  - Rebuild the modular HTML5/CSS3/Bootstrap 5/ES6 JS/Chart.js frontend connected to live JWT APIs.

### Page 36 — Week 27 (Suggested: Mar 2026, Week 2)
- **Work done by Students:**
  - Engineered the shared frontend architecture: custom executive stylesheet (`css/style.css`) and centralized JWT API/RBAC helper (`js/api.js`) with automatic session handling, role-gated DOM controls, live alert badges, and toast notifications.
  - Rebuilt **Login** (`index.html`), **Executive Dashboard** (`dashboard.html` + `dashboard.js`), **Products Catalog** (`products.html` + `products.js`), and **Suppliers** (`suppliers.html` + `suppliers.js`) connected 100% to live Spring Boot APIs.
  - Verified Chart.js monthly revenue trend, stock health doughnut, and category revenue bar visualizations.
- **Agenda for next meeting:**
  - Complete remaining enterprise frontend modules: Warehouses, Inventory Ledger, Sales/CSV Upload, and AI Demand Forecast Hub.

### Page 37 — Week 28 (Suggested: Mar 2026, Week 3)
- **Work done by Students:**
  - Built **Multi-Warehouse Network & Atomic Transfer** UI (`warehouses.html` + `warehouses.js`) with capacity utilization bars and transfer ledger.
  - Built **Real-Time Inventory & Adjustment** UI (`inventory.html` + `inventory.js`) and **Sales POS + Bulk CSV Importer** UI (`sales.html` + `sales.js`).
  - Built the **AI Demand Forecasting & ML Intelligence Hub** (`demand-prediction.html` + `prediction.js`) displaying interactive Chart.js forecasts with 95% confidence bands, Multi-Model Tournament comparison table, Explainable AI feature importance chart, downloadable Matplotlib PNG plots, ABC-XYZ matrix tab, and Isolation Forest anomalies tab.
- **Agenda for next meeting:**
  - Complete Reorders/POs (GRN), Executive Reports & Audit Trail, and Profile/User RBAC frontend pages.

### Page 38 — Week 29 (Suggested: Mar 2026, Week 4)
- **Work done by Students:**
  - Built **Smart Reorder Alerts & Purchase Orders (GRN)** workspace (`recommendations.html` + `recommendations.js`) with 1-click Issue PO and Receive GRN actions.
  - Built **Executive Reports & Governance Audit Trail** (`reports.html` + `reports.js`) with CSV downloads, print-ready PDF CSS media rules, and Admin/Manager audit logs.
  - Built **Profile, BCrypt Password Update & Admin User RBAC Management** (`profile.html` + `profile.js`), completing all 11 live frontend pages.
- **Agenda for next meeting:**
  - Write comprehensive automated unit and integration tests for both Python ML and Java Spring Boot services.

### Page 39 — Week 30 (Suggested: Apr 2026, Week 1 — *Review IV Prep*)
- **Work done by Students:**
  - Authored automated Pytest suite (`ml-service-python/tests/test_ml_engine.py`) validating health endpoints, exact SRS ROP/$Q_{\text{reorder}}$ math, 4-model ML forecasting + Matplotlib output, Cold-Start fallback, ABC-XYZ segmentation, and anomaly detection (**5/5 tests passing**).
  - Authored JUnit 5 + Spring MockMvc integration tests (`SmartSupplyIntegrationTest.java`) verifying JWT/RBAC access control, ACID sale deduction, atomic inter-warehouse transfers, and Alert → PO → GRN lifecycle (**3/3 tests passing**).
  - Resolved Pandas 3.x deprecation warnings (`day_of_week`, `day_of_year`) for clean production logs.
- **Agenda for next meeting:**
  - Execute live end-to-end multi-service validation, containerize with Docker Compose, and present Project Review IV.

### Page 40 — Week 31 (Suggested: Apr 2026, Week 2 — *Review IV*)
- **Work done by Students:**
  - Executed full-stack live E2E verification across Spring Boot (`:8080`) + Python FastAPI (`:8001`) + Frontend: verified XGBoost champion selection (`SKU-1001`, RMSE `5.303`, Dynamic ROP `148`), Cold-Start fallback (`SKU-1013`), ABC-XYZ matrix (`AX:5, AY:1, BX:2, BY:2, CX:4`), and Isolation Forest scanning 2,160 sales points (29 anomalies flagged).
  - Created `docker-compose.yml`, service Dockerfiles, Nginx reverse-proxy config, and Windows one-click launcher (`start-local.bat` / `start-local.ps1`).
  - Presented **Project Review IV** demonstrating live system execution, ML evaluation metrics, and test results before the expert panel.
- **Agenda for next meeting:**
  - Audit and align Stage-I/Stage-II documentation, fix literature references, and generate high-DPI architecture/ERD/workflow figures.

### Page 41 — Week 32 (Suggested: Apr 2026, Week 3)
- **Work done by Students:**
  - Audited the Stage-I report and resolved documentation discrepancies: aligned ERD with the 12-table production MySQL schema (`password_hash`, `unit_cost`, multi-warehouse, PO/GRN, audit tables) and aligned Table 5.1 with the 4-model ML tournament.
  - Replaced mismatched references with verified IEEE citations matching Chapter 2 literature survey papers and removed stray draft lines.
  - Generated 300-DPI publication-quality PNG diagrams (`fig_1_system_workflow.png`, `fig_2_ml_forecasting_pipeline.png`, `fig_3_aligned_enterprise_erd.png`) for the final report.
- **Agenda for next meeting:**
  - Draft Stage-II report chapters: Implementation Details, Testing & Test Cases, Results & Performance Discussion.

### Page 42 — Week 33 (Suggested: Apr 2026, Week 4)
- **Work done by Students:**
  - Wrote the **Implementation & Architecture** chapter detailing Spring Boot layered services, JWT security flow, MySQL schema, FastAPI ML microservice, and role-based UI workflows.
  - Documented unit, integration, API (Swagger), and end-to-end test case tables with expected vs. actual outcomes.
  - Captured dashboard screenshots, Matplotlib forecast plots, and model comparison tables (Ridge vs. Random Forest vs. GBR vs. XGBoost MAE/RMSE/MAPE/$R^2$) for the **Results & Discussion** chapter.
- **Agenda for next meeting:**
  - Compile the complete 50–80 page Final Project Report and submit the draft to the project guide for review.

### Page 43 — Week 34 (Suggested: May 2026, Week 1)
- **Work done by Students:**
  - Consolidated the complete Final Project Report (Chapters 1–9: Introduction, Literature Survey, SRS, System Design, Implementation, Testing, Results & Performance Analysis, Conclusion & Future Scope, References, and Appendix).
  - Verified strict adherence to ZCOER formatting guidelines (A4 bond paper, 1.25" left / 1" other margins, Times New Roman 12pt body / 14pt bold centered chapter titles, 1.15 line spacing, centered figure/table captions).
  - Submitted the complete draft report and GitHub/source package to the project guide for final verification.
- **Agenda for next meeting:**
  - Incorporate final guide remarks, perform plagiarism/proofreading check, and complete hardbound printing.

### Page 44 — Week 35 (Suggested: May 2026, Week 2)
- **Work done by Students:**
  - Incorporated final guide review corrections across diagrams, result tables, and conclusion sections.
  - Completed proofreading, verified all table/figure numbering, and prepared hardbound copies + softcopy CD/repository archive (`README.md`, `database/schema.sql`, Docker & local launchers).
  - Updated all Weekly Meeting Reports in the Project Work Book and obtained guide verification signatures.
- **Agenda for next meeting:**
  - Final rehearsal of the live system demo and viva-voce Q&A preparation for SPPU Stage-II Examination.

### Page 45 — Week 36 (Suggested: May 2026, Week 3 — *Final Submission & Viva Prep*)
- **Work done by Students:**
  - Conducted full dry-run rehearsal of the live end-to-end demonstration (Admin/Manager/Staff RBAC login, live sale deduction, inter-warehouse transfer, bulk CSV upload, XGBoost vs. RF/GBR/Ridge forecast, Cold-Start SKU fallback, 1-click PO & GRN receipt, ABC-XYZ, and Anomaly Detection).
  - Prepared viva-voce defense notes covering mathematical ROP/Safety Stock formulas, chronological validation (preventing data leakage), ACID optimistic locking, and scalability via Docker Compose.
  - Submitted final certified Project Report and completed Project Work Book to the Computer Engineering Department, ZCOER, Pune.
- **Agenda for next meeting:**
  - Final SPPU Project Work Stage-II Oral & Practical Examination.

---

## Page 46 — Contribution of the Project Work (Optional)
- **Publications:** If you publish a paper from this project (e.g., in IEEE/IJACSA/UGC Care/National Conference), enter its title, e.g., *"AI-Powered Smart Supply Chain and Inventory Optimization Using Multi-Model Demand Forecasting and Dynamic Reorder Policies"*; otherwise mark `Not Applicable`.
- **Patents / Project Competition Participation:** Fill in any project exhibition/hackathon/Avishkar/Smart India Hackathon entries if participated; otherwise mark `Not Applicable`.
