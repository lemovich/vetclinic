# Inlämning 2 – vetclinic (Emil, lemovich)

Redovisningen finns i [`inlamning2/inlmn2_lemovich.md`](inlamning2/inlmn2_lemovich.md)
och all SQL i [`inlamning2/inlmn2_lemovich.sql`](inlamning2/inlmn2_lemovich.sql).

## Köra projektet

1. Kopiera `.env.example` till `.env` och välj ett lösenord.
2. Starta MySQL: `docker compose up -d`
3. Kör `inlamning2/inlmn2_lemovich.sql` mot databasen.
4. Sätt miljövariablerna i körkonfigurationen innan Java-klasserna körs:
   `DB_URL=jdbc:mysql://localhost:3306/vetclinic`, `DB_USER=root`, `DB_PASSWORD=<lösenordet från .env>`

## Java-klasser (`org.example.vet`)

| Klass | Uppgift |
|---|---|
| `JdbcPetLister` | 7 – listar alla djur med JDBC |
| `Pet`, `JpaPetLister` | 7 – listar alla djur med JPA/Hibernate |
| `PetFinder` | 8 – `findPetsByName` med `PreparedStatement` |

Inga lösenord finns i koden – allt läses från miljövariabler.
