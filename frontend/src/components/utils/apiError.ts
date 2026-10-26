
export async function readApiError(res:Response): Promise<string>
{
    if (res.status == 403)
        return "You don't have permission to do this";
    if(res.status>=500)
        return "Server error, Please Try again later.";
    const data = await res.json().catch(()=> null);
    return data?.detail || `Request failed (${res.status})`;
}