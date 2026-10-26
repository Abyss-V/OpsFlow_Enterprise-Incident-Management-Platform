import { useNavigate } from 'react-router-dom'
import '../App.css'

const Notfound = () => {
  const navigate = useNavigate()
  return (
    <section className="notfound-container">
        <h1>
            404
        </h1>
        <h3>Not Found</h3>
        <h4>The resource requested could not be found on this server!</h4>
        <a onClick={()=>navigate("/")} style={{textDecoration:"underline",cursor:"pointer"}}>Go back</a>
    </section>
  )
}

export default Notfound