# ClearPath team split

Use the numbered order below to merge feature branches into `develop`. Base the next branch on the updated `develop`, or rebase it after its dependencies merge. Use the commit message shown under each branch and stage exactly the listed files. Paths are relative to the repository root.

Each file has one branch owner. The controller for each feature owns both its JSON endpoints and the route that renders its page. The UI branches own the templates, shared assets, and page tests. The domain branch owns all repositories, including queries used later by workflows. Factory behavior is exercised by the clearance request tests, and the terminal approval flow is exercised by the approval service tests.

If distributing the completed working tree, use a separate copy as the source and copy each branch's listed files into a checkout of the starting revision before staging. Each feature PR can then show its own changes. Run `mvn -B clean verify` after each merge. After merging `docs/readme`, run the full verification and open the `develop` → `main` PR.

## 1. `feature/project-setup` · Member A

Commit `build: configure Spring Boot and Maven`.

- `.gitignore`
- `pom.xml`
- `src/main/java/com/clearpath/ClearPathApplication.java`
- `src/main/resources/application.yml`
- `src/test/resources/application-test.yml`

## 2. `feature/domain-model` · Member A

Commit `feat: model users, departments, and clearance records`.

- `src/main/java/com/clearpath/entity/ApprovalStep.java`
- `src/main/java/com/clearpath/entity/ClearanceRequest.java`
- `src/main/java/com/clearpath/entity/Department.java`
- `src/main/java/com/clearpath/entity/Remark.java`
- `src/main/java/com/clearpath/entity/RequestStatus.java`
- `src/main/java/com/clearpath/entity/Role.java`
- `src/main/java/com/clearpath/entity/RoleName.java`
- `src/main/java/com/clearpath/entity/StepStatus.java`
- `src/main/java/com/clearpath/entity/StudentType.java`
- `src/main/java/com/clearpath/entity/User.java`
- `src/main/java/com/clearpath/repository/ApprovalStepRepository.java`
- `src/main/java/com/clearpath/repository/ClearanceRequestRepository.java`
- `src/main/java/com/clearpath/repository/DepartmentRepository.java`
- `src/main/java/com/clearpath/repository/RemarkRepository.java`
- `src/main/java/com/clearpath/repository/RoleRepository.java`
- `src/main/java/com/clearpath/repository/UserRepository.java`

## 3. `feature/global-exception-handling` · Member A

Commit `feat: standardize API error responses`.

- `src/main/java/com/clearpath/exception/GlobalExceptionHandler.java`

## 4. `feature/security-auth` · Member A

Commit `feat: add form login, student registration, and seed data`.

- `src/main/java/com/clearpath/config/SecurityConfig.java`
- `src/main/java/com/clearpath/config/SeedData.java`
- `src/main/java/com/clearpath/security/DatabaseUserDetailsService.java`
- `src/main/java/com/clearpath/controller/AuthController.java`
- `src/main/java/com/clearpath/dto/AuthDtos.java`
- `src/main/java/com/clearpath/service/AuthService.java`
- `src/test/java/com/clearpath/IntegrationTestSupport.java`
- `src/test/java/com/clearpath/controller/AuthControllerIntegrationTest.java`
- `src/test/java/com/clearpath/service/AuthServiceTest.java`

## 5. `feature/ui-auth-layout` · Member A

Commit `feat: add login, registration, and role navigation`.

- `src/main/resources/templates/layout.html`
- `src/main/resources/templates/login.html`
- `src/main/resources/templates/register.html`
- `src/main/resources/static/assets/clearpath.css`
- `src/main/resources/static/assets/forms.js`
- `src/test/java/com/clearpath/controller/AuthPagesIntegrationTest.java`

## 6. `feature/department-module` · Member C

Commit `feat: add department CRUD and workflow safeguards`.

- `src/main/java/com/clearpath/controller/DepartmentController.java`
- `src/main/java/com/clearpath/dto/DepartmentDtos.java`
- `src/main/java/com/clearpath/service/DepartmentService.java`
- `src/test/java/com/clearpath/controller/DepartmentControllerIntegrationTest.java`
- `src/test/java/com/clearpath/service/DepartmentServiceTest.java`

## 7. `feature/approval-chain` · Member C

Commit `feat: assemble resident and non-resident approval routes`.

- `src/main/java/com/clearpath/pattern/chain/ApprovalHandler.java`
- `src/main/java/com/clearpath/pattern/chain/DepartmentHandler.java`
- `src/main/java/com/clearpath/pattern/chain/LibraryHandler.java`
- `src/main/java/com/clearpath/pattern/chain/AccountsHandler.java`
- `src/main/java/com/clearpath/pattern/chain/HallHandler.java`
- `src/main/java/com/clearpath/pattern/factory/ApprovalChainFactory.java`

## 8. `feature/notification-observer` · Member B

Commit `feat: notify students of committed clearance status changes`.

- `src/main/java/com/clearpath/pattern/observer/RequestObserver.java`
- `src/main/java/com/clearpath/pattern/observer/RequestSubject.java`
- `src/main/java/com/clearpath/pattern/observer/StatusNotifier.java`
- `src/main/java/com/clearpath/pattern/adapter/NotificationSender.java`
- `src/main/java/com/clearpath/pattern/adapter/ConsoleMailer.java`
- `src/main/java/com/clearpath/pattern/adapter/EmailNotificationAdapter.java`
- `src/test/java/com/clearpath/pattern/observer/StatusNotifierTest.java`

## 9. `feature/clearance-request` · Member B

Commit `feat: submit, track, edit, and cancel clearance requests`.

- `src/main/java/com/clearpath/controller/ClearanceRequestController.java`
- `src/main/java/com/clearpath/dto/ClearanceDtos.java`
- `src/main/java/com/clearpath/service/ClearanceRequestService.java`
- `src/main/java/com/clearpath/exception/InvalidStateTransitionException.java`
- `src/main/java/com/clearpath/pattern/state/RequestState.java`
- `src/main/java/com/clearpath/pattern/state/SubmittedState.java`
- `src/main/java/com/clearpath/pattern/state/InReviewState.java`
- `src/main/java/com/clearpath/pattern/state/ApprovedState.java`
- `src/main/java/com/clearpath/pattern/state/RejectedState.java`
- `src/main/java/com/clearpath/pattern/state/CancelledState.java`
- `src/test/java/com/clearpath/controller/ClearanceRequestControllerIntegrationTest.java`
- `src/test/java/com/clearpath/service/ClearanceRequestServiceTest.java`

## 10. `feature/approval-service` · Member C

Commit `feat: enforce ordered officer approvals and rejection remarks`.

- `src/main/java/com/clearpath/controller/ApprovalController.java`
- `src/main/java/com/clearpath/dto/ApprovalDtos.java`
- `src/main/java/com/clearpath/service/ApprovalService.java`
- `src/test/java/com/clearpath/controller/ApprovalControllerIntegrationTest.java`
- `src/test/java/com/clearpath/service/ApprovalServiceTest.java`

## 11. `feature/admin-user-management` · Member A

Commit `feat: manage user accounts, roles, and statistics`.

- `src/main/java/com/clearpath/controller/AdminUserController.java`
- `src/main/java/com/clearpath/dto/AdminDtos.java`
- `src/main/java/com/clearpath/service/AdminUserService.java`
- `src/test/java/com/clearpath/controller/AdminUserControllerIntegrationTest.java`
- `src/test/java/com/clearpath/service/AdminUserServiceTest.java`

## 12. `feature/ui-student` · Member B

Commit `feat: show student request history and progress`.

- `src/main/resources/templates/student.html`
- `src/test/java/com/clearpath/controller/StudentPageIntegrationTest.java`

## 13. `feature/ui-officer-admin` · Member C

Commit `feat: add officer and administrator workspaces`.

- `src/main/resources/templates/officer.html`
- `src/main/resources/templates/admin.html`
- `src/test/java/com/clearpath/controller/StaffPagesIntegrationTest.java`

## 14. `feature/dockerize` · Member A

Commit `build: package ClearPath and PostgreSQL with Docker Compose`.

- `Dockerfile`
- `docker-compose.yml`
- `.env.example`
- `.dockerignore`

## 15. `feature/ci-pipeline` · Member A

Commit `ci: verify pull requests and trigger Render deployment`.

- `.github/workflows/ci.yml`

## 16. `docs/readme` · Member A, B, and C

Commit `docs: explain ClearPath and its team workflow`.

- `README.md`
- `SPLIT_GUIDE.md`

For the shared documentation branch, take turns editing `README.md` so all three members can contribute without overlapping patches.

| Member | README sections |
| --- | --- |
| A | Overview, Roles and access, Run locally, Architecture and ER diagrams, CI/CD, and the registration and admin API rows. Also owns this split guide. |
| B | Student workflow, State, Observer, Adapter, and the clearance request API rows. |
| C | Approval sequence, Chain of Responsibility, Factory, and the approval and department API rows. |

Suggested documentation commits in order are `docs: document setup and architecture`, `docs: describe the student clearance lifecycle`, and `docs: explain department approvals and routing`.
