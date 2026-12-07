# MyGreeter — System Architecture

```mermaid
graph LR
    User -->|UI / API| MyGreeter[MyGreeter]
    MyGreeter -->|REST| JSONPlaceholder
    MyGreeter --> DB[(Postgres)]
```
