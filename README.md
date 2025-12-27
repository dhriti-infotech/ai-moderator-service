# ai-moderator-service
The AI Moderator micro-service is responsible to moderate the response from the real AI GPT engines, and filter outs the content by keeping in mind the child safety

# 🏥 Medical Record Accessibility – AI-Powered RAG System

An AI-powered backend system to make **medical records easily searchable, safe, and accessible** for doctors using **Retrieval-Augmented Generation (RAG)**.

Built with **Java, Spring Boot, Spring AI (Ollama), PostgreSQL + pgvector**, and designed with **healthcare-grade data integrity**.

---

## 🚀 Problem Statement

Medical records are often:
- Scattered across PDFs, notes, lab systems
- Hard to search quickly
- Risky during emergencies
- Prone to duplication and errors

This system enables:
- 🔍 Natural language search over medical records
- 🧠 AI-generated summaries grounded in real data
- 🔐 Strict patient data isolation
- ⚡ Fast retrieval using vector embeddings

---

## 🧠 High-Level Architecture

Doctor UI (React)
↓ (patient_code + question)
Spring Boot API
↓
Patient → Medical Document → Medical Embedding (pgvector)
↓
Vector Search (patient-aware)
↓
Ollama Embeddings + Ollama Chat (RAG)

--- 

## 🛠 Tech Stack

| Layer | Technology |
|----|----|
Backend | Java 17, Spring Boot |
AI | Spring AI + Ollama |
LLM | llama3.x |
Embeddings | nomic-embed-text |
Database | PostgreSQL |
Vector DB | pgvector |
Ingestion | Multipart upload (PDF / TXT) |

---

## 🆔 Patient Identification Strategy

### Two Identifiers per Patient

| Column | Purpose |
|----|----|
`id (UUID)` | Internal system primary key |
`patient_code (VARCHAR)` | Human-readable unique ID |

➡ **UUIDs are never exposed to users**  
➡ Doctors & UI use `patient_code`

---

### 🧩 Patient Code Format

Generated **in Java backend only**:

---

[first 4 letters of name]

[MMYY of DOB]

[last 4 chars of govt_id_nbr]

[2 random digits]


#### Example
Name: Rahul
DOB: 1994-08-21
Govt ID: 123456789012

Patient Code → RAHU08940123

---


- Unique
- Readable
- Collision-safe (DB enforced)

---

## 🗄 Final Database Schema

### 🧑‍⚕️ patient

```sql
CREATE TABLE patient (
    id UUID PRIMARY KEY,
    patient_code VARCHAR(20) NOT NULL,
    name TEXT NOT NULL,
    dob DATE,
    gender TEXT,
    govt_id_type TEXT,
    govt_id_nbr TEXT,
    contact_info TEXT,
    address TEXT,
    created_at TIMESTAMP DEFAULT now()
); 

Constraints

CREATE UNIQUE INDEX patient_code_unique
ON patient (patient_code);

CREATE UNIQUE INDEX patient_govt_id_unique
ON patient (govt_id_type, govt_id_nbr)
WHERE govt_id_nbr IS NOT NULL;

```

### 📄 medical_document```
```sql

CREATE TABLE medical_document (
    id UUID PRIMARY KEY,
    patient_id UUID NOT NULL,
    type TEXT,
    source_name TEXT,
    created_at TIMESTAMP DEFAULT now(),

    CONSTRAINT medical_document_patient_fk
        FOREIGN KEY (patient_id)
        REFERENCES patient(id)
        ON DELETE CASCADE
);

```

### 🧠 medical_embedding```
```sql

CREATE TABLE medical_embedding (
    id UUID PRIMARY KEY,
    document_id UUID NOT NULL,
    content TEXT,
    embedding VECTOR(768),

    CONSTRAINT medical_embedding_document_fk
        FOREIGN KEY (document_id)
        REFERENCES medical_document(id)
        ON DELETE CASCADE
);
```

### 🔌 PostgreSQL Setup
```sql

CREATE EXTENSION IF NOT EXISTS vector;

Vector Index (after data ingestion)

CREATE INDEX medical_embedding_vector_idx
ON medical_embedding
USING ivfflat (embedding vector_cosine_ops)
WITH (lists = 100);

```

### 📥 Document Upload Flow

Upload file (PDF / TXT)

Extract text

Insert into medical_document

Chunk text

Generate embeddings

Store in medical_embedding

### Prevent duplicates based on file content, not filename

While uploading the medical document and storing embeddings, compute a hash (e.g., SHA-256) of the file content. 
Before inserting a new document into the medical_document table, check if a document with the same hash already 
exists for the patient. If it does, reject the upload to prevent duplicates.

This is how enterprise systems do it.
```sql

Add a content_hash column:
ALTER TABLE medical_document
ADD COLUMN content_hash TEXT;

Create uniqueness:
CREATE UNIQUE INDEX medical_document_unique_patient_hash
ON medical_document (patient_id, content_hash);

```
--- 

### 🔍 Patient-Aware Vector Search (CRITICAL)

⚠️ Global vector search is NOT allowed

```sql
SELECT
    me.content,
    md.source_name
FROM medical_embedding me
JOIN medical_document md
    ON me.document_id = md.id
WHERE md.patient_id = :patientId
ORDER BY me.embedding <-> :queryVector
LIMIT 5;
```
✔ Prevents cross-patient data leakage
✔ Mandatory for healthcare compliance


### 🤖 AI Query (RAG)
Endpoint
```bash
POST /api/medical/ask

```

Request
```bash
{
"patientCode": "RAHU08940123",
"question": "List allergies and current medications"
}

```

```bash
Response

{
"summary": "Patient is allergic to penicillin and is currently prescribed Metformin.",
"sources": ["doctor_note.txt"]
}
```

### 🔐 Security & Compliance

Patient isolation enforced at query level

Foreign keys prevent orphan data

No AI hallucination (context-only prompts)

No patient data leaves local system (Ollama)


### ❌ What This System Never Does

❌ Expose UUIDs

❌ Allow cross-patient search

❌ Store embeddings without documents

❌ Diagnose patients (AI assists only)

### 🧪 Useful Verification Queries
```sql
SELECT COUNT(*) FROM patient;
SELECT COUNT(*) FROM medical_document;
SELECT COUNT(*) FROM medical_embedding;


\d+ patient;
\d+ medical_document;
\d+ medical_embedding;

```

### 📈 Future Enhancements

Role-based access (Doctor / Nurse)

Source highlighting in UI

Clinical timeline view

React doctor dashboard

FHIR / HL7 integration

Audit logging

---


### 🧠 High-Level System Architecture (Conceptual)

```sql

┌────────────────────┐
│   Doctor / Admin   │
│   React Frontend   │
│ (patient_code + Q) │
└─────────┬──────────┘
          │ HTTPS
          ▼
┌─────────────────────────────┐
│      Spring Boot API        │
│  (Medical Record Service)   │
│                             │
│ ┌─────────────────────────┐ │
│ │ Authentication / RBAC   │ │
│ └─────────────────────────┘ │
│                             │
│ ┌─────────────────────────┐ │
│ │ MedicalQueryService     │ │
│ │  (RAG Orchestrator)     │ │
│ └─────────┬───────────────┘ │
│           │                 │
│           ▼                 │
│ ┌─────────────────────────┐ │
│ │ VectorSearchService     │ │
│ │ (Patient-aware search)  │ │
│ └─────────┬───────────────┘ │
└───────────┼─────────────────┘
            │ SQL + pgvector
            ▼
┌─────────────────────────────────────┐
│            PostgreSQL               │
│ ┌───────────────┐                   │
│ │ patient       │                   │
│ │ (UUID + code) │                   │ 
│ └───────┬───────┘                   │
│         ▼                           │ 
│ ┌───────────────┐                   │
│ │ medical_doc   │                   │
│ └───────┬───────┘                   │
│         ▼                           │
│ ┌───────────────┐                   │
│ │ medical_embed │◄── pgvector       │
│ └───────────────┘                   │
└─────────────────────────────────────┘
            │
            ▼
┌─────────────────────────────┐
│        Ollama (Local)       │
│ ┌──────────┐ ┌───────────┐  │
│ │ Chat LLM │ │ Embedding │  │
│ │ llama3.x │ │ nomic-emb │  │
│ └──────────┘ └───────────┘  │
└─────────────────────────────┘


```

---

### 🧩 Mermaid Diagram (For README / Docs)

You can paste this directly into GitHub Markdown (Mermaid supported).

```sql
flowchart TD
    UI[React Doctor UI]
    API[Spring Boot API]
    RAG[MedicalQueryService<br/>RAG Orchestrator]
    VS[VectorSearchService<br/>Patient-aware]
    PG[(PostgreSQL + pgvector)]
    P[patient]
    D[medical_document]
    E[medical_embedding]
    OLL[Ollama<br/>Chat + Embeddings]

    UI -->|patient_code + question| API
    API --> RAG
    RAG --> VS
    VS -->|SQL + vector| PG
    PG --> P
    P --> D
    D --> E
    RAG -->|context| OLL
    OLL -->|answer| RAG
    RAG --> API
    API --> UI

```





