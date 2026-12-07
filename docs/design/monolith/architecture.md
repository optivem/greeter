# MyGreeter — System Architecture

```mermaid
graph LR
    User -->|UI / API| MyGreeter[MyGreeter]
    MyGreeter -->|REST| ERP
    MyGreeter -->|REST| Clock
```
