ALTER TABLE services
DROP CONSTRAINT fk_service_team;

ALTER TABLE services
    ADD CONSTRAINT fk_service_team
        FOREIGN KEY (responsible_team_id)
            REFERENCES teams(id)
            ON DELETE RESTRICT;

ALTER TABLE incidents
DROP CONSTRAINT incidents_assigned_team_id_fkey;

ALTER TABLE incidents
    ADD CONSTRAINT incidents_assigned_team_id_fkey
        FOREIGN KEY (assigned_team_id)
            REFERENCES teams(id)
            ON DELETE RESTRICT;