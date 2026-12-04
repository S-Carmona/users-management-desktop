package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.*;
import com.jcaa.usersmanagement.application.port.in.educando.EducandoQueriesUseCase;
import com.jcaa.usersmanagement.application.port.in.export.ExportEducandoReportUseCase;
import com.jcaa.usersmanagement.application.service.*;
import com.jcaa.usersmanagement.application.service.educando.EducandoReportService;
import com.jcaa.usersmanagement.application.service.export.ExportEducandoReportService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.BrevoAttachmentEmailAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ProviderRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.educando.EducandoQueryRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.EducandoController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ProviderController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import jakarta.validation.Validator;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

public final class DependencyContainer {

    private static final String DB_HOST = "db.host";
    private static final String DB_PORT = "db.port";
    private static final String DB_NAME = "db.name";
    private static final String DB_USER = "db.username";
    private static final String DB_PASSWORD = "db.password";

    private static final String SMTP_HOST = "smtp.host";
    private static final String SMTP_PORT = "smtp.port";
    private static final String SMTP_USER = "smtp.username";
    private static final String SMTP_PASSWORD = "smtp.password";
    private static final String SMTP_FROM = "smtp.from.address";
    private static final String SMTP_FROM_NAME = "smtp.from.name";

    private final UserController userController;
    private final ProviderController providerController;
    private final EducandoController educandoController;
    private final ExportEducandoReportUseCase exportUseCase;

    public DependencyContainer() {
        final AppProperties properties = new AppProperties();

        final Connection connection = buildDatabaseConnection(properties);
        initializeSchema(connection);
        final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);

        final SmtpConfig smtpConfig = buildSmtpConfig(properties);
        final JavaMailEmailSenderAdapter emailSender = new JavaMailEmailSenderAdapter(smtpConfig);
        final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

        final Validator validator = ValidatorProvider.buildValidator();

        final CreateUserUseCase createUserUseCase =
                new CreateUserService(userRepository, userRepository, emailNotification, validator);
        final UpdateUserUseCase updateUserUseCase =
                new UpdateUserService(userRepository, userRepository, userRepository, emailNotification, validator);
        final DeleteUserUseCase deleteUserUseCase =
                new DeleteUserService(userRepository, userRepository, validator);
        final GetUserByIdUseCase getUserByIdUseCase = new GetUserByIdService(userRepository, validator);
        final GetAllUsersUseCase getAllUsersUseCase = new GetAllUsersService(userRepository);
        final LoginUseCase loginUseCase = new LoginService(userRepository, validator);

        this.userController =
                new UserController(
                        createUserUseCase,
                        updateUserUseCase,
                        deleteUserUseCase,
                        getUserByIdUseCase,
                        getAllUsersUseCase,
                        loginUseCase);

        final ProviderRepositoryMySQL providerRepository = new ProviderRepositoryMySQL(connection);
        final CreateProviderUseCase createProviderUseCase =
                new CreateProviderService(providerRepository, providerRepository);
        final UpdateProviderUseCase updateProviderUseCase =
                new UpdateProviderService(providerRepository, providerRepository);
        final DeleteProviderUseCase deleteProviderUseCase =
                new DeleteProviderService(providerRepository, providerRepository);
        final GetProviderByIdUseCase getProviderByIdUseCase =
                new GetProviderByIdService(providerRepository);
        final GetAllProvidersUseCase getAllProvidersUseCase =
                new GetAllProvidersService(providerRepository);

        this.providerController =
                new ProviderController(
                        createProviderUseCase,
                        updateProviderUseCase,
                        deleteProviderUseCase,
                        getProviderByIdUseCase,
                        getAllProvidersUseCase);

        final EducandoQueryRepositoryMySQL educandoQueryRepository =
                new EducandoQueryRepositoryMySQL(connection);
        final EducandoQueriesUseCase EducandoQueriesUseCase =
                new EducandoReportService(educandoQueryRepository);
        this.educandoController = new EducandoController(EducandoQueriesUseCase);

        final BrevoAttachmentEmailAdapter brevoAttachmentAdapter =
                new BrevoAttachmentEmailAdapter(smtpConfig);
        this.exportUseCase =
                new ExportEducandoReportService(
                        List.of(
                                new JsonReportExportStrategy(),
                                new ExcelReportExportStrategy(),
                                new PdfReportExportStrategy()),
                        brevoAttachmentAdapter);
    }

    public UserController userController() {
        return userController;
    }

    public ProviderController providerController() {
        return providerController;
    }

    public EducandoController educandoController() {
        return educandoController;
    }

    public ExportEducandoReportUseCase exportUseCase() {
        return exportUseCase;
    }

    private static void initializeSchema(final Connection connection) {
        try (InputStream is = DependencyContainer.class.getClassLoader().getResourceAsStream("schema.sql")) {
            if (is == null) return;
            final String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            for (final String rawStmt : sql.split(";")) {
                final String stmt = rawStmt.trim();
                if (!stmt.isEmpty()) {
                    try (Statement statement = connection.createStatement()) {
                        statement.execute(stmt);
                    }
                }
            }
        } catch (final Exception exception) {
            throw new IllegalStateException("Error ejecutando schema.sql en la BD remota: " + exception.getMessage(), exception);
        }
    }

    private static Connection buildDatabaseConnection(final AppProperties properties) {
        final DatabaseConfig config =
                new DatabaseConfig(
                        properties.get(DB_HOST),
                        properties.getInt(DB_PORT),
                        properties.get(DB_NAME),
                        properties.get(DB_USER),
                        properties.get(DB_PASSWORD));
        return DatabaseConnectionFactory.createConnection(config);
    }

    private static SmtpConfig buildSmtpConfig(final AppProperties properties) {
        return new SmtpConfig(
                properties.get(SMTP_HOST),
                properties.getInt(SMTP_PORT),
                properties.get(SMTP_USER),
                properties.get(SMTP_PASSWORD),
                properties.get(SMTP_FROM),
                properties.get(SMTP_FROM_NAME));
    }
}
