---
sessionId: session-261117-141850-ddu0
---

# Requirements

### Overview

Currently, the project has only a single empty `TasktrackerApplicationTests.java` (context loads test). No unit or integration tests exist for any of the 4 modules (Users, Projects, Tasks, ProjectMembers).

### What We Have

| Layer | Files | Test Coverage |
|---|---|---|
| **Controllers** | 4 (User, Project, Task, ProjectMember) | ❌ None |
| **Services** | 4 (User, Project, Task, ProjectMember) | ❌ None |
| **Repositories** | 4 (User, Project, Task, ProjectMember) | ❌ None |
| **Mappers** | 4 (User, Project, Task, ProjectMember) | ❌ None |
| **Exceptions** | 2 (ResourceNotFoundException, BadRequestException) + GlobalExceptionHandler | ❌ None |
| **Security** | SecurityConfig, SecurityUtil | ❌ None |

### Test Dependencies Available

- ✅ `spring-boot-starter-test` (JUnit 5, Mockito, AssertJ, Hamcrest)
- ✅ `spring-boot-starter-security-test` (MockMvc with security)
- ❌ H2 Database (not present — needed for integration tests without PostgreSQL)

### What We Will Do

#### Phase 1: Add H2 Database for Tests
- Add H2 in-memory database dependency (test scope) so integration tests don't require PostgreSQL
- Create test `application.properties` with H2 config

#### Phase 2: Unit Tests (Mock-based, no database)
- **Service Layer**: Test each service with mocked repositories (UserService, ProjectService, TaskService, ProjectMemberService)
- **Mapper Layer**: Test DTO ↔ Entity mapping (UserMapper, ProjectMapper, TaskMapper, ProjectMemberMapper)
- **Exception Layer**: Test custom exceptions return correct HTTP status

#### Phase 3: Integration Tests (Spring Boot Test with H2)
- **Controller Layer**: Test all REST endpoints with `@SpringBootTest` + `MockMvc` (UserController, ProjectController, TaskController, ProjectMemberController)
- **Repository Layer**: Test repository query methods with actual database (UserRepository, ProjectRepository, TaskRepository, ProjectMemberRepository)

#### Phase 4: Security Tests
- Test role-based access control (401 without token, 403 wrong role, 200 correct role)
- Test SecurityUtil JWT extraction

### Expected Test Count

| Category | Tests |
|---|---|
| Service Unit Tests | ~20 (5 per service) |
| Mapper Unit Tests | ~8 (2 per mapper) |
| Controller Integration Tests | ~24 (6 per controller) |
| Repository Integration Tests | ~12 (3 per repository) |
| Security Tests | ~6 |
| **Total** | **~70 tests** |

### Delivery Plan (6 Stages)

1. **Setup test infrastructure** — Add H2 dependency and test configuration
2. **Service unit tests** — Mock-based tests for all 4 services
3. **Mapper unit tests** — DTO ↔ Entity mapping tests for all 4 mappers
4. **Controller integration tests** — MockMvc tests for all 4 controllers
5. **Repository integration tests** — Database-backed tests for all 4 repositories
6. **Security tests** — Role-based access control and JWT extraction tests


# Delivery Steps

###   Step 1: Setup test infrastructure (H2 + test config)
Add H2 in-memory database for tests and create test configuration.
- Add `h2` dependency (test scope) to `pom.xml`
- Create `src/test/resources/application.properties` with H2 config, Flyway disabled, and test-specific settings
- Verify test configuration loads correctly

###   Step 2: Service unit tests (all 4 services)
Create unit tests for all 4 services using mocked repositories.
- `UserServiceTest.java` — test createUser, getAllUsers (with filters), getUserById, replaceUser, patchUser, deleteUser, uniqueness validation
- `ProjectServiceTest.java` — test createProject, getAllProjects (with filter), getProjectById, replaceProject, patchProject, deleteProject
- `TaskServiceTest.java` — test createTask, getAllTasks (with filters), getTaskById, replaceTask, patchTask, deleteTask, reference validation
- `ProjectMemberServiceTest.java` — test addMember, getMembersByProjectId, getProjectsByUserId, removeMember, duplicate check

###   Step 3: Mapper unit tests (all 4 mappers)
Create unit tests for all 4 mappers — DTO to Entity and Entity to DTO mapping.
- `UserMapperTest.java` — test toEntity, updateEntity, applyPatch, toResponse
- `ProjectMapperTest.java` — test toEntity, updateEntity, applyPatch, toResponse
- `TaskMapperTest.java` — test toEntity, updateEntity, applyPatch, toResponse
- `ProjectMemberMapperTest.java` — test toEntity, toResponse

###   Step 4: Controller integration tests (all 4 controllers)
Create integration tests for all 4 controllers using MockMvc with Spring Boot test context.
- `UserControllerTest.java` — test POST, GET (all/filter), GET (by ID), PUT, PATCH, DELETE with proper HTTP status codes
- `ProjectControllerTest.java` — test POST, GET (all/filter), GET (by ID), PUT, PATCH, DELETE
- `TaskControllerTest.java` — test POST, GET (all/filter), GET (by ID), PUT, PATCH, DELETE
- `ProjectMemberControllerTest.java` — test POST, GET, DELETE

###   Step 5: Repository integration tests (all 4 repositories)
Create integration tests for all 4 repositories with H2 in-memory database.
- `UserRepositoryTest.java` — test findByUsernameContainingIgnoreCase, findByEmailContainingIgnoreCase, pagination
- `ProjectRepositoryTest.java` — test findByNameContainingIgnoreCase, pagination
- `TaskRepositoryTest.java` — test findByProjectId, findByStatus, findByPriority, findByTitleContainingIgnoreCase, pagination
- `ProjectMemberRepositoryTest.java` — test findById_projectId, findById_userId

###   Step 6: Security and exception tests
Create security tests for role-based access control and JWT extraction.
- `SecurityConfigTest.java` — test 401 without token, 403 wrong role, 200 correct role for each endpoint
- `SecurityUtilTest.java` — test getCurrentUserId extraction from JWT
- `GlobalExceptionHandlerTest.java` — test exception handling returns correct JSON responses