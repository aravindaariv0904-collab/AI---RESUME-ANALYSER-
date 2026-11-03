# AI Resume Analyzer & ATS Optimization Engine

[![CI Status](https://github.com/aravindaariv0904-collab/AI---RESUME-ANALYSER-/actions/workflows/ci.yml/badge.svg)](https://github.com/aravindaariv0904-collab/AI---RESUME-ANALYSER-/actions)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-21%20LTS-ED8B00?style=flat&logo=openjdk)](https://openjdk.org/)
[![FastAPI](https://img.shields.io/badge/FastAPI-005571?style=flat&logo=fastapi)](https://fastapi.tiangolo.com/)
[![React](https://img.shields.io/badge/React-20232A?style=flat&logo=react)](https://react.dev/)
[![TailwindCSS](https://img.shields.io/badge/TailwindCSS-38B2AC?style=flat&logo=tailwind-css)](https://tailwindcss.com/)
[![Node.js](https://img.shields.io/badge/Node.js-339933?style=flat&logo=nodedotjs)](https://nodejs.org/)

An intelligent, multi-tier ATS (Applicant Tracking System) simulation and resume optimization platform. The system parses PDF and text resumes, extracts technical skills and domain proficiencies, compares them against target job descriptions using **Google Gemini** or a local Scikit-Learn TF-IDF cosine-similarity fallback, and delivers recruiter-grade analytics dashboards.

---

## 📋 Table of Contents
- [System Architecture](#-system-architecture)
- [Key Features](#-key-features)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Quick Start](#-quick-start)
- [Testing & Quality Assurance](#-testing--quality-assurance)
- [API Documentation](#-api-documentation)
- [License](#-license)

---

## 🏗️ System Architecture

```mermaid
graph TD
    Client[React Frontend - :5173] -->|PDF / Text + Target Role| Gateway[Express Backend - :5000]
    Gateway -->|Forward file & role| AIService[Python FastAPI NLP Service - :8000]
    AIService -->|Verify API Keys| LLM[Google Gemini 2.5 Flash API]
    AIService -.->|Offline / Fallback| LocalNLP[Scikit-Learn TF-IDF Engine]
    Gateway -->|Store History| DB[(MongoDB)]
    JavaDesktop[Java Native Desktop App] -->|Direct Parsing + SQLite| LocalEngine[Java Engine]
```

---

## ✨ Key Features

1. **Dual Run Modes:**
   - **Modern Full-Stack Web App:** React UI with dark-mode theming, animations, and interactive skill gap badges.
   - **Native Java Desktop Pro App:** Zero-config JavaFX interface backed by SQLite and Apache PDFBox.
2. **AI-Powered Evaluation:**
   - Semantic skill extraction powered by Google Gemini 2.5 Flash.
   - High-performance offline fallback powered by Scikit-Learn TF-IDF & Cosine Similarity.
3. **Actionable ATS Feedback:**
   - Real-time score from 0 to 100 based on target job profiles.
   - Missing skills, strengths, and weaknesses breakdown.
   - Personalized project suggestions and hackathon recommendations.
4. **Automated Testing Suite:**
   - Java JUnit 5 unit tests.
   - Python Pytest test client suite.
   - Node.js Jest and Supertest suite.
   - Full-stack Google Chrome End-to-End browser automated testing via Puppeteer.

---

## 💻 Tech Stack

| Tier | Technologies |
|---|---|
| **Core Java Engine** | Java 21 LTS, Apache PDFBox, Google Gson, JavaFX, SQLite JDBC, JUnit 5 |
| **Python AI Microservice** | Python 3.11+, FastAPI, Uvicorn, Google GenAI SDK, PyPDF2, Scikit-Learn, Pytest |
| **Backend API Gateway** | Node.js, Express, Mongoose, JWT Authentication, Multer, Jest, Supertest |
| **Web Frontend** | React 19, Vite, Tailwind CSS v4, Lucide Icons, Framer Motion |
| **Testing & CI/CD** | Puppeteer Core, GitHub Actions CI Pipeline |

---

## 📁 Project Structure

```text
AI---RESUME-ANALYSER-/
├── .github/workflows/ci.yml       # GitHub Actions automated test & build pipeline
├── src/main/java/                 # Java Native core engine & desktop GUI
├── src/test/java/                 # JUnit 5 test suite
├── ai-service/                    # Python FastAPI AI service with Gemini & TF-IDF
│   ├── tests/                     # Pytest suite
│   ├── main.py
│   └── requirements.txt
├── backend/                       # Node.js Express REST API & Auth service
│   ├── routes/
│   ├── models/
│   └── tests/                     # Jest & Supertest test suite
├── website/                       # React + Vite + Tailwind frontend
│   └── src/
├── browser_test.cjs               # Headless Chrome automated E2E browser test
├── pom.xml                        # Maven configuration for Java engine
└── run.bat                        # Unified one-click Windows launcher
```

---

## 🚀 Quick Start

### Option 1: One-Click Launcher (Windows)
Double-click `run.bat` in the root folder, or execute:
```bat
.\run.bat
```
Select **[1]** for the Web Application (starts AI Service, Backend, and Frontend automatically), or **[2]** for the Java Desktop application.

### Option 2: Running Services Manually

#### 1. Python AI Service
```bash
cd ai-service
pip install -r requirements.txt
uvicorn main:app --host 127.0.0.1 --port 8000 --reload
```

#### 2. Backend Gateway
```bash
cd backend
npm install
npm run dev
```

#### 3. React Frontend
```bash
cd website
npm install
npm run dev
```
Open **http://localhost:5173** in your browser.

---

## 🧪 Testing & Quality Assurance

To execute all test suites locally:

```bash
# 1. Java Unit Tests
mvn test

# 2. Python AI Service Tests
cd ai-service && pytest tests/

# 3. Node.js Backend Tests
cd backend && npm test

# 4. React Production Build
cd website && npm run build

# 5. Full Browser End-to-End Automated Testing
node browser_test.cjs
```

---

## 📄 License
Distributed under the MIT License. See [LICENSE](LICENSE) for more information.
