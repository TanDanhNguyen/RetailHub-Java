package com.retailhub.infrastructure.persistence.mapper;

import com.retailhub.domain.entity.StockMovement;
import com.retailhub.domain.enums.StockMovementType;
import com.retailhub.infrastructure.persistence.entity.StockMovementJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class StockMovementMapper {

    public StockMovementJpaEntity toEntity(StockMovement movement) {
        return new StockMovementJpaEntity(
                movement.getProductId(),
                movement.getWarehouseId(),
                toDatabaseType(movement.getType()),
                Math.abs(movement.getQuantityChange()),
                movement.getQuantityChange(),
                movement.getQuantityAfter(),
                movement.getReason(),
                movement.getOccurredAt()
        );
    }

    public StockMovement toDomain(StockMovementJpaEntity entity) {
        return StockMovement.reconstitute(
                entity.getId(),
                entity.getProductId(),
                entity.getWarehouseId(),
                toDomainType(entity.getMovementType()),
                entity.getQuantityChange(),
                entity.getQuantityAfter(),
                entity.getReason(),
                entity.getOccurredAt()
        );
    }

    private String toDatabaseType(StockMovementType type) {
        return switch (type) {
            case IN -> "INBOUND";
            case OUT -> "OUTBOUND";
            case ADJUSTMENT -> "ADJUSTMENT";
        };
    }

    private StockMovementType toDomainType(String movementType) {
        return switch (movementType) {
            case "INBOUND" -> StockMovementType.IN;
            case "OUTBOUND" -> StockMovementType.OUT;
            case "ADJUSTMENT" -> StockMovementType.ADJUSTMENT;
            default -> throw new IllegalArgumentException(
                    "Unsupported stock movement type: " + movementType
            );
        };
    }
}