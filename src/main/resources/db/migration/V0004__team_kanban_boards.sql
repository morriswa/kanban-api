alter table kanban_board
    alter column user_id drop not null,
    add column team_id uuid;
