package org.emat.mapper;

import org.emat.entity.Stage;

/** Helpers for exposing a {@link Stage} in response DTOs. */
public final class StageLabels {

    private StageLabels() {}

    public static Long idOf(Stage stage) {
        return stage != null ? stage.getId() : null;
    }

    /** Formats a stage as {@code STAGE} or {@code STAGE.SUB_STAGE}, matching IA registration. */
    public static String labelOf(Stage stage) {
        if (stage == null) {
            return null;
        }
        return stage.getSubStage() != null
                ? stage.getStage() + "." + stage.getSubStage()
                : stage.getStage();
    }
}
