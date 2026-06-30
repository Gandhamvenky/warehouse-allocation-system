# Contributing to Warehouse Allocation System

Thank you for your interest in contributing to the Warehouse Allocation System! This document provides guidelines and instructions for contributing to the project.

## Getting Started

### Prerequisites

- Java 17 or later
- Maven 3.6+
- MySQL 8.0+
- Git

### Setup Development Environment

1. **Clone the Repository**
   ```bash
   git clone https://github.com/your-username/warehouse-allocation-system.git
   cd warehouse-allocation-system
   ```

2. **Create MySQL Database**
   ```bash
   mysql -u root -p
   CREATE DATABASE warehouse_data;
   EXIT;
   ```

3. **Update Database Credentials** (if different from default)
   ```bash
   # Edit src/main/resources/application.properties
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

4. **Build the Project**
   ```bash
   mvn clean install
   ```

5. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

6. **Run Tests**
   ```bash
   mvn clean test
   ```

## Project Structure

```
warehouse-allocation-system/
├── src/
│   ├── main/
│   │   ├── java/com/example/warehouse/
│   │   │   ├── config/        # Spring configuration
│   │   │   ├── controller/    # REST API endpoints
│   │   │   ├── dto/           # Data Transfer Objects
│   │   │   ├── exception/     # Exception handling
│   │   │   ├── model/         # JPA entities
│   │   │   ├── repository/    # Data access layer
│   │   │   └── service/       # Business logic
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── schema.sql     # Database schema
│   │       └── data.sql       # Sample data
│   └── test/java/             # Unit tests
├── docs/                       # Documentation
├── pom.xml                     # Maven configuration
├── README.md                   # Project README
└── .gitignore                  # Git ignore rules
```

## Code Style Guidelines

### Java Conventions

1. **Naming Conventions**
   - Classes: PascalCase (e.g., `WarehouseService`)
   - Methods: camelCase (e.g., `allocateInventory`)
   - Constants: UPPER_SNAKE_CASE (e.g., `MAX_CAPACITY`)
   - Variables: camelCase (e.g., `productId`)

2. **Code Formatting**
   - Use 4 spaces for indentation
   - Maximum line length: 120 characters
   - Use meaningful variable names
   - Add comments for complex logic

3. **Documentation**
   - Add JavaDoc comments to public methods and classes
   - Use meaningful commit messages
   - Update README if adding new features

### Example: Properly Documented Method

```java
/**
 * Allocates inventory from the warehouse with the highest available stock.
 *
 * @param productId      the ID of the product to allocate
 * @param quantity       the quantity to allocate
 * @return               the allocation record with status CONFIRMED
 * @throws BusinessRuleException if allocation fails
 */
public AllocationResponse allocateInventory(Long productId, Integer quantity) {
    // Implementation...
}
```

## Git Workflow

### 1. Create a Feature Branch

```bash
git checkout -b feature/your-feature-name
```

Branch naming convention:
- `feature/` - for new features
- `bugfix/` - for bug fixes
- `refactor/` - for code refactoring
- `docs/` - for documentation updates

### 2. Make Changes

- Commit frequently with clear messages
- Keep commits focused and atomic
- Reference issue numbers in commit messages if applicable

Example commit messages:
```
git commit -m "feat: Add stock transfer validation"
git commit -m "fix: Resolve inventory concurrency issue"
git commit -m "docs: Update API documentation"
```

### 3. Test Your Changes

```bash
# Run all tests
mvn clean test

# Run specific test class
mvn test -Dtest=AllocationServiceTest

# Run tests with coverage
mvn clean test jacoco:report
# View coverage: target/site/jacoco/index.html
```

### 4. Push and Create Pull Request

```bash
git push origin feature/your-feature-name
```

Then create a Pull Request on GitHub with:
- Clear title and description
- Reference to related issues
- Screenshots/evidence if UI changes
- Test coverage improvements

## Testing Guidelines

### Unit Tests

- Aim for at least 70% code coverage
- Test happy path and error scenarios
- Use meaningful test names
- Mock external dependencies

Example:
```java
@Test
void testAllocateInventorySuccess() {
    // Arrange
    Long productId = 1L;
    Integer quantity = 10;
    
    // Act
    AllocationResponse response = allocationService.allocateInventory(productId, quantity);
    
    // Assert
    assertThat(response.getStatus()).isEqualTo(AllocationStatus.CONFIRMED);
    assertThat(response.getQuantity()).isEqualTo(quantity);
}
```

### Integration Tests

- Test database interactions
- Verify API endpoints work end-to-end
- Use H2 or embedded MySQL for testing

## Database Changes

When modifying the database schema:

1. Update `schema.sql` with new table/column definitions
2. Update `data.sql` if sample data needs adjustment
3. Update relevant JPA entities
4. Add migration documentation if needed
5. Test locally with MySQL

## Documentation

- Update README.md if adding new features
- Add comments to complex business logic
- Update API examples if endpoints change
- Document any new environment variables

## Reporting Issues

When reporting bugs:
1. Check if issue already exists
2. Provide detailed reproduction steps
3. Include error logs and stack traces
4. Specify Java, MySQL, and OS versions
5. Add relevant code snippets

## Pull Request Process

1. Update documentation (README.md, code comments)
2. Ensure tests pass: `mvn clean test`
3. Check test coverage is maintained or improved
4. Verify no new warnings/errors
5. Rebase on main if needed
6. Request review from maintainers
7. Address review feedback
8. Merge after approval

## Performance Considerations

- Use pagination for large result sets
- Add indexes for frequently queried columns
- Use lazy loading for entity relationships
- Optimize database queries
- Monitor N+1 query problems

## Security Guidelines

- Never commit sensitive data (passwords, API keys)
- Use parameterized queries to prevent SQL injection
- Validate all user inputs
- Use appropriate HTTP status codes
- Implement proper error messages

## Code Review Checklist

Before submitting a PR, verify:

- [ ] Code follows project style guidelines
- [ ] All tests pass locally
- [ ] Test coverage maintained or improved
- [ ] No sensitive data in commits
- [ ] Documentation updated
- [ ] Commit messages are clear
- [ ] No breaking changes (or clearly documented)
- [ ] Performance impact considered
- [ ] Dependencies updated if needed

## Need Help?

- Check existing issues and discussions
- Review project documentation in `/docs`
- Look at existing code examples
- Ask in pull request comments
- Check README for development setup

---

**Thank you for contributing!** 🎉

For questions or suggestions, please open an issue or discussion on GitHub.
