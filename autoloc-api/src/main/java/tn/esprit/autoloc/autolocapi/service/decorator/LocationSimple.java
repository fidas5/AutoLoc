package tn.esprit.autoloc.autolocapi.service.decorator;

import java.math.BigDecimal;
import java.util.Objects;

public class LocationSimple implements Location {

    private final BigDecimal prixBase;

    public LocationSimple(BigDecimal prixBase) {
        this.prixBase = Objects.requireNonNull(
                prixBase, "Le prix de base est obligatoire");

        if (prixBase.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Le prix de base ne peut pas être négatif");
        }
    }

    @Override
    public BigDecimal calculerPrix() {
        return prixBase;
    }
}