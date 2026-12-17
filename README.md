# Mínim 2 - EJ2: Question Submission Service

Implementation of a question form using a REST API created using Jersey.

The POST method is called using Retrofit2

* **Endpoint:** `POST /dsaApp/question`
* **Model:** `Question` (`date`, `title`, `message`, `sender`)
* **Validation:** Returns `400 Bad Request` if `title` or `message` is missing/empty; returns `201 Created` with the submitted `Question` JSON on success.

#### Example Request Payload
```json
{
  "date": "2026-12-17 17:30:01",
  "title": "Level X",
  "message": "¿Cómo se puede pasar la pantalla X ...?",
  "sender": "Peca"
}

