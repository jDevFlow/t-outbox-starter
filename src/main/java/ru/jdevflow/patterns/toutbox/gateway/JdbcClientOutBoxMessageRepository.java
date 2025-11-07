package ru.jdevflow.patterns.toutbox.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.util.Assert;

public class JdbcClientOutBoxMessageRepository implements OutBoxMessageRepository {

    private static final String MIGRATION_SCRIPT = """
            CREATE TABLE IF NOT EXISTS out_box_message(
              id UUID PRIMARY KEY,
              unique_request_id VARCHAR NOT NULL,
              version INTEGER NOT NULL,
              invocation TEXT NOT NULL,
              last_attempt_time TIMESTAMPTZ,
              next_attempt_time TIMESTAMPTZ,
              attempts INTEGER NOT NULL,
              payload JSONB NOT NULL,
              status TEXT DEFAULT 'NEW',              -- NEW, PROCESSING, PUBLISHED, FAILED
              created_at TIMESTAMPTZ DEFAULT now(),
              updated_at TIMESTAMPTZ
            );
            """;

    private static final String INSERT_SQL = """
            INSERT INTO out_box_message(
            id,
            unique_request_id,
            version,
            invocation,
            next_attempt_time,
            attempts,
            payload,
            status,
            created_at)
            VALUES ( :id, :uniqueRequestId, :version, :invocation, :nextAttemptTime,
                    :attempts, :payload::jsonb, :status, :createAt);
            """;

    private static final String UPDATE_SQL = """
            UPDATE out_box_message SET
            version = ?,
            last_attempt_time = now(),
            next_attempt_time = ?,
            attempts = ?,
            status = ?,
            updated_at = now()
            WHERE id = ? AND version = ?;
            """;

    private static final String SELECT_SQL = """
            SELECT id,
            unique_request_id,
            version,
            invocation,
            last_attempt_time,
            next_attempt_time,
            attempts,
            payload,
            status,
            created_at,
            updated_at
            FROM out_box_message
            WHERE status = :status AND invocation= :invocation AND next_attempt_time < now() AND attempts < :maxAttempts
            ORDER BY created_at 
            FOR UPDATE SKIP LOCKED
            LIMIT :limitRecordCount;
            """;

    private final JdbcClient jdbcClient;
    private final ObjectMapper objectMapper;

    public JdbcClientOutBoxMessageRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
        jdbcClient.sql(MIGRATION_SCRIPT).update();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
    }

    @Override
    public void save(OutBoxMessage<?> outBoxMessage) {
        var updated = jdbcClient.sql(INSERT_SQL)
                .param("id", outBoxMessage.getId())
                .param("uniqueRequestId", outBoxMessage.getUniqueRequestId())
                .param("version", outBoxMessage.getVersion())
                .param("invocation", outBoxMessage.getInvocation())
                .param("nextAttemptTime", Timestamp.from(outBoxMessage.getNextAttemptTime()))
                .param("attempts", outBoxMessage.getAttempts())
                .param("payload", convertToJsonString(outBoxMessage.getPayload()))
                .param("status", outBoxMessage.getStatus().name())
                .param("createAt", Timestamp.from(outBoxMessage.getCreatedAt()))
                .update();

        Assert.state(updated == 1, "Failed to save OutBoxMessage " + outBoxMessage.getId());
    }

    @Override
    public void update(OutBoxMessage<?> outBoxMessage) {
        var updated = jdbcClient.sql(UPDATE_SQL)
                .params(List.of(
                        outBoxMessage.getVersion(),
                        Timestamp.from(outBoxMessage.getNextAttemptTime()),
                        outBoxMessage.getAttempts(),
                        outBoxMessage.getStatus().name(),
                        outBoxMessage.getId(),
                        outBoxMessage.getVersion() - 1
                        ))
                .update();

        Assert.state(updated == 1, "Failed to update OutBoxMessage " + outBoxMessage.getId());
    }

    @Override
    public void delete(OutBoxMessage<?> outBoxMessage) {

    }

    @Override
    public <T> List<OutBoxMessage<T>> findAll(Class<T> classPayload, String status,
                                              String invocation,
                                              int limitRecordCount,
                                              int maxAttempts) {
        return jdbcClient.sql(SELECT_SQL)
                .param("status", status)
                .param("invocation", invocation)
                .param("limitRecordCount", limitRecordCount)
                .param("maxAttempts", maxAttempts)
                .query(new OutBoxMesssageRowMapper<>(classPayload))
                .list();
    }

    private String convertToJsonString(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Error converting to JSON", e);
        }
    }
}
