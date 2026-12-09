# Design patterns în Home Renovation Planner

Pachet de bază: `com.example.reno`

| Pattern | Unde este | Cum funcționează |
|---|---|---|
| **Composite** | `model/Element` (componenta), `model/Section` (compozitul), `Renovation`, `Room`, `Task` (extind `Section`); frunzele `Leaf` → `Note`, `Photo`, `PhotoProxy`, `Expense`, `Duration` | `Section` ține o listă de `children`. Frunzele aruncă `UnsupportedOperationException` la `add`/`remove`/`get`. Un element are cel mult un părinte: `Section.add` aruncă `IllegalStateException` dacă `parent != null`; `remove` eliberează părintele. |
| **Strategy** | `model/NoteStrategy`, `PlainNote`, `UpperNote`, `BulletNote`, `NoteStyle` | `Note.render()` deleagă strategiei alese după `NoteStyle` (`PLAIN` text simplu, `UPPER` majuscule, `BULLET` prefix `•`). Adăugarea unui stil nou nu modifică `Note`. |
| **Proxy (virtual)** | `model/PhotoProxy` (proxy), `model/Photo` (obiectul real) | `PhotoProxy` ține doar `url`-ul. `Photo` (care face `sleep` 500 ms în constructor) se creează abia la `render()`, o singură dată (cache în `realPhoto`). Sumarul, cuprinsul și arborele nu îl încarcă (`isLoaded()` rămâne `false`). |
| **Visitor** | `model/Visitor` (8 metode `visit`), `visitor/RenderVisitor`, `SummaryVisitor`, `TocVisitor`, `TreeDtoVisitor` | Fiecare element are `accept(Visitor)`. `Renovation`/`Room`/`Task` apelează `visitor.visit(this)` și apoi `accept` pe copii. Operațiile (text, sumar, cuprins, DTO pentru JSON) se adaugă fără să modifice modelul. |
| **Chain of Responsibility** | `filter/RequestLoggingFilter` (`OncePerRequestFilter`, `@Component`) | O verigă din lanțul de filtre: loghează `--> METODĂ URI`, pasează cererea cu `chain.doFilter(...)`, apoi loghează `<-- METODĂ URI STATUS (ms)`. |
| **Command** | `command/Command<T>`, `CommandContext`, `CommandInvoker`, `GetAllRenovationsCommand`, `GetRenovationByIdCommand`, `CreateRenovationCommand`, `UpdateRenovationCommand`, `DeleteRenovationCommand` | `RenovationController` (clientul) construiește comanda cu un `CommandContext` (service + id + request) și o dă lui `CommandInvoker`, care doar o execută. Se aplică CRUD-ului pe `Renovation`. |
| **Adapter** (peste Repository) | Target: `repository/CrudRepository<T,ID>`. Adapter: `JpaRepositoryAdapter` și `RenovationRepositoryAdapter`, `RoomRepositoryAdapter`, `TaskRepositoryAdapter`, `ItemRepositoryAdapter`. Adaptee: `RenovationJpaRepository`, `RoomJpaRepository`, `TaskJpaRepository`, `ItemJpaRepository` (extind `JpaRepository`) | `RenovationService` depinde doar de `CrudRepository` (nu moștenește nimic din Spring Data). Adaptorul implementează `CrudRepository` și deleagă către `JpaRepository`. |
| **Dependency Injection** | Toate clasele Spring (`RenovationService`, controllere, adaptoare, `TreeBuilder`) | Dependențele se primesc prin constructor. |
| **Separare entități / model** (+ builder) | `entity/*` (JPA) vs `model/*` (Composite); `builder/TreeBuilder` | Entitățile se salvează în H2; `TreeBuilder` construiește arborele Composite din ele (pozele devin `PhotoProxy`). Visitorii lucrează pe Composite, deci logica de domeniu nu depinde de JPA. |

## Fluxul unei cereri `GET /api/renovations/{id}/summary`
1. `RequestLoggingFilter` loghează cererea (Chain of Responsibility).
2. `RenovationController` → `RenovationService.summary(id)`.
3. `RenovationService` citește entitatea prin `CrudRepository` (Adapter) și o transformă în Composite cu `TreeBuilder`.
4. Arborele este vizitat de `SummaryVisitor` (Visitor) și rezultă `SummaryDto`.
5. Filtrul loghează statusul și durata.
