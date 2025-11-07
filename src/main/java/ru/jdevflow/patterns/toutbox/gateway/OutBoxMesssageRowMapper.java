package ru.jdevflow.patterns.toutbox.gateway;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.jdevflow.patterns.toutbox.dto.DeliveryStatus;
import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.RowMapper;

public class OutBoxMesssageRowMapper<T> implements RowMapper<OutBoxMessage<T>> {

    private static final Logger log = LoggerFactory.getLogger(OutBoxMesssageRowMapper.class);

    private final Class<T> typeParameterClass;
    private final ObjectMapper objectMapper;

    public OutBoxMesssageRowMapper(Class<T> typeParameterClass) {
        this.typeParameterClass = typeParameterClass;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
    }

    @Override
    public OutBoxMessage<T> mapRow(ResultSet rs, int rowNum) throws SQLException {
        OutBoxMessage<T> outBoxMessage = new OutBoxMessage<>();
//        ResultSetMetaData metaData = rs.getMetaData();
//        for (int i = 1; i <= metaData.getColumnCount(); i++) {
//            log.debug("Column: {}, Type: {}, Class: {}", metaData.getColumnName(i), metaData.getColumnTypeName(i), metaData.getColumnClassName(i));
//        }

        outBoxMessage.setId(rs.getObject("id", UUID.class));
        outBoxMessage.setUniqueRequestId(rs.getObject("unique_request_id", String.class));
        outBoxMessage.setVersion(rs.getObject("version", Integer.class));
        outBoxMessage.setInvocation(rs.getObject("invocation", String.class));
        outBoxMessage.setLastAttemptTime(timestampToInstant(rs.getTimestamp("last_attempt_time")));
        outBoxMessage.setNextAttemptTime(timestampToInstant(rs.getTimestamp("next_attempt_time")));
        outBoxMessage.setAttempts(rs.getObject("attempts", Integer.class));
        outBoxMessage.setStatus(DeliveryStatus.valueOf(rs.getString("status")));
        outBoxMessage.setCreatedAt(timestampToInstant(rs.getTimestamp("created_at")));
        outBoxMessage.setUpdatedAt(timestampToInstant(rs.getTimestamp("updated_at")));

        try {
            T payload = objectMapper.readValue(rs.getString("payload"), typeParameterClass);
            outBoxMessage.setPayload(payload);
        } catch (SQLException e) {
            throw new SQLException("Error parsing JSONB data", e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error mapping json to payload:", e);
        }
        return outBoxMessage;
    }

    private Instant timestampToInstant(Timestamp timestamp) {
        if (timestamp == null) {
            return null;
        }
        return timestamp.toInstant();
    }
}
