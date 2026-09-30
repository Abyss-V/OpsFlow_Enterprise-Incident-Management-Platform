ALTER TABLE users ALTER COLUMN workspace_id DROP NOT NULL;

ALTER TABLE users ADD COLUMN is_verified  BOOLEAN DEFAULT FALSE NOT NULL ;

ALTER TABLE users ADD COLUMN PASSWORD VARCHAR(255) NOT NULL;
ALTER TABLE users DROP CONSTRAINT fk_user_workspace;
ALTER TABLE teams DROP CONSTRAINT fk_team_workspace;
ALTER TABLE services DROP CONSTRAINT fk_service_workspace;
ALTER TABLE services DROP CONSTRAINT fk_service_team;
ALTER TABLE users ADD CONSTRAINT fk_user_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE;
ALTER TABLE teams ADD CONSTRAINT fk_team_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE;
ALTER TABLE services ADD CONSTRAINT fk_service_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE;
ALTER TABLE services ADD CONSTRAINT fk_service_team FOREIGN KEY (responsible_team_id) REFERENCES teams(id) ON DELETE SET NULL ;
ALTER TABLE incidents DROP CONSTRAINT incidents_owner_id_fkey;
ALTER TABLE incidents ADD CONSTRAINT incidents_owner_id_fkey FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE ;
ALTER TABLE incidents DROP CONSTRAINT incidents_workspace_id_fkey;
ALTER TABLE incidents ADD CONSTRAINT incidents_workspace_id_fkey FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE;
ALTER TABLE incidents DROP CONSTRAINT incidents_reporter_id_fkey;
ALTER TABLE incidents ADD CONSTRAINT incidents_reporter_id_fkey FOREIGN KEY (reporter_id) REFERENCES users(id) ON DELETE RESTRICT ;
ALTER TABLE incidents DROP CONSTRAINT incidents_service_id_fkey;
ALTER TABLE incidents ADD CONSTRAINT incidents_service_id_fkey FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE RESTRICT;
ALTER TABLE incidents DROP CONSTRAINT incidents_assigned_team_id_fkey;
ALTER TABLE incidents ADD CONSTRAINT incidents_assigned_team_id_fkey FOREIGN KEY (assigned_team_id) REFERENCES teams(id) ON DELETE CASCADE;
ALTER TABLE users DROP CONSTRAINT users_team_id_fkey;
ALTER TABLE users ADD CONSTRAINT users_team_id_fkey FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE SET NULL ;

