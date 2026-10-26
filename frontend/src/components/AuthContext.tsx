
import { createContext,useContext,useState,type ReactNode } from "react"
import { useNavigate } from "react-router-dom";
type AuthContextType = 
{
    token: string| null;
    isAuthenticated: boolean;
    login: (token:string) => void;
    logout:()=>void;
}
const AuthContext =  createContext<AuthContextType| null>(null);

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
export function useAuth()
{
    const context = useContext(AuthContext);
    if(!context)
        {
            throw new Error("useAuth must be used inside AuthProvider")
        }
    return context;
}