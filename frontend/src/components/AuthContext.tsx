import { useState, type ReactNode } from "react"
import { useNavigate } from "react-router-dom";
import { AuthContext } from "./auth-context"

export function AuthProvider({children}:{children:ReactNode})
{
    const navigate = useNavigate()
    const [token,setToken] = useState<string|null>(()=>localStorage.getItem("token"));
    function login(jwt:string)
    {
        localStorage.setItem("token",jwt);
        setToken(jwt);
    }
    function logout()
    {
        localStorage.removeItem("token")
        setToken(null);
        navigate("/")
        

    }
    return(
        <AuthContext.Provider value={{token,isAuthenticated:token !== null, login, logout}}>
            {children}
        </AuthContext.Provider>
    )
}
