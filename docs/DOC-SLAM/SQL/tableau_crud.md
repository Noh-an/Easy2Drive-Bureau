# Matrice CRUD : droits des comptes MySQL (Easy2Drive)
 
Base de données: `devdb`
 
**Légende :** **C** = Create (`INSERT`), **R** = Read (`SELECT`), **U** = Update (`UPDATE`), **D** = Delete (`DELETE`), **-** = aucun droit.
 
| Table | secrétaire | directeur | formateur | élève | authentification |
|---|:---:|:---:|:---:|:---:|:---:|
| **Utilisateur** | C R U D | C R U D | - R U - | - R U - | - R - - |
| **Eleve** | C R U D | C R U D | - R U - | - R U - | - R - - |
| **Formateur** | C R U D | C R U D | - R U - | - R - - | - R - - |
| **AutoEcole** | C R U D | C R U D | - R - - | - R - - | - R - - |
| **Lecon** | C R U D | C R U D | - R - - | C R U - | - - - - |
| **Archivage** | C R U D | C R U D | - - - - | - - - - | - - - - |
| **MotDePasse** | - - - - | - - - - | - - - - | - - - - | C R U - |