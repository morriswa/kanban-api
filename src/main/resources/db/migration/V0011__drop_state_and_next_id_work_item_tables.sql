BEGIN;

ALTER TABLE work_item_view
    ADD COLUMN state_id uuid;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM work_item_state AS state
        LEFT JOIN work_item_view AS view
            ON view.board_id = state.board_id
            AND view.work_item_id = state.work_item_id
        WHERE view.board_id IS NULL
    ) THEN
        RAISE EXCEPTION 'work_item_state contains rows without a matching work_item_view';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM work_item_state
        GROUP BY board_id, work_item_id
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION 'work_item_state contains duplicate board_id/work_item_id pairs';
    END IF;
END;
$$;

UPDATE work_item_view AS view
SET state_id = state.state_id
FROM work_item_state AS state
WHERE view.board_id = state.board_id
    AND view.work_item_id = state.work_item_id;

ALTER TABLE work_item_view
    ALTER COLUMN state_id SET NOT NULL,
    ADD CONSTRAINT work_item_view_state_id_key UNIQUE (state_id);

DROP TABLE work_item_state;
DROP TABLE next_work_item_id;

COMMIT;
