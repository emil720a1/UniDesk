# UniDesk C# — Clean Architecture

Курсова реалізація інформаційної системи університету на ASP.NET Core 9, Entity Framework Core і SQLite.

## Архітектура

- `UniDesk.Domain` — сутності, інваріанти та обмеження предметної області.
- `UniDesk.Application` — контракти репозиторію та Unit of Work.
- `UniDesk.Infrastructure` — EF Core DbContext, конфігурації, repository і seed даних.
- `UniDesk.Web` — MVC/API presentation layer.
- `UniDesk.Tests` — доменні unit-тести.

## Запуск

```bash
dotnet restore UniDesk.slnx
dotnet run --project UniDesk.Web
```

Після запуску API доступне за адресою, яку покаже ASP.NET Core. Основні endpoints:

- `GET /api/faculties`
- `POST /api/faculties`
- `PUT /api/faculties/{id}`
- `DELETE /api/faculties/{id}`
- `GET /api/students?search=Олег`
- `POST /api/students`
- `GET /api/reports/group-counts`
- `GET /api/reports/course-averages`
- `GET /api/reports/debts`

## Перевірка

```bash
dotnet build UniDesk.slnx
dotnet test UniDesk.slnx
```

## Матеріали курсової

- Пояснювальна записка: `Пояснювальна_записка_UniDesk.docx` та `.pdf`.
- Презентація до захисту: `Презентація_Університет.pptx`.
- SQL-схема, seed-дані, представлення, тригери та інформаційні запити — у корені репозиторію.
