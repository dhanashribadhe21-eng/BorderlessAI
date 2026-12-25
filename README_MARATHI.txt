BORDERLESSAI - CLEANED PROJECT PACKAGE

Folder structure:
- frontend: HTML/CSS/JavaScript pages
- backend: Spring Boot source code and Maven wrapper
- database: exported MySQL database

IMPORTANT:
1. Install Java 17 and MySQL 8, then open MySQL Workbench.
2. Import database/borderlessai_db.sql (Server > Data Import > Import from Self-Contained File).
3. In backend/src/main/resources/application.properties, DB username/password are read from environment variables. For easiest local run, set DB_PASSWORD to your MySQL root password in Windows terminal before starting backend.
4. Gemini AI requires a Google Gemini API key. Set GOOGLE_API_KEY in Windows terminal. Without it, AI Chat, Compliance AI, Risk AI and PDF AI analysis will not work; non-AI database features can still run.
5. Open terminal in backend folder and run: .\mvnw.cmd clean spring-boot:run
6. Open frontend/index.html in a browser. Backend runs at http://localhost:8081.

PowerShell example (replace values with your own; do not share keys/passwords):
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
$env:GOOGLE_API_KEY="YOUR_GEMINI_API_KEY"
.\mvnw.cmd clean spring-boot:run

Do not upload/share real API keys or database passwords.

NOTE: This package is organized from the uploaded source and includes PDFBox 3.0.6.
A full runtime verification still needs to be done on your Windows PC with your local Java,
MySQL credentials and Gemini key. Existing upload records refer to files from the source
project; upload files included here may not cover every historic record.

ONLINE DEPLOYMENT PREPARATION (December 2026)
- Backend is Docker-ready for Render. Blueprint file: ../render.yaml
- Persistent upload storage is configurable with UPLOAD_DIR; Render disk is mounted at /var/data.
- Backend port uses PORT supplied by the hosting platform.
- Database URL uses SPRING_DATASOURCE_URL. Configure a MySQL 8-compatible hosted database and provide its JDBC URL, DB_USERNAME and DB_PASSWORD in Render environment variables.
- GOOGLE_API_KEY must be configured in Render for Gemini-powered features.
- Frontend API base is configured in frontend/config.js. After backend deployment, change BORDERLESS_API_BASE to the exact HTTPS Render service URL, then redeploy the frontend folder to Vercel.
- Do not commit passwords or API keys. Existing SQL dump should be imported into the hosted database before backend startup.
- The project has not yet been deployed or runtime-verified against a hosted database/Gemini account.
