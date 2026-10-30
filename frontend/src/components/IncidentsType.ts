export type IncidentsType =
{
    items:{
    id:string;
    title:string;
    description:string;
    status:string;
    createdAt:string;
    version:number;
    workspace:string;
    reporter:string;
    service:string;
    owner:string | null;
    assignedTeam:string;
    severity:string;
    priority:string;
    closedAt:string | null;
    resolvedAt:string | null;
    resolution:string | null;
    }[];
    nextCursor:string | null;
}