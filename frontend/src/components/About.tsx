import React from 'react'
import Navbar from './Navbar'
import Footer from './Footer'
import type { ProfileType } from './ProfileType'

const About = ({profile}:{profile:ProfileType}) => {
  return (
    <>
    <Navbar profile={profile}/>
    <div className='about'>
        <h1>About</h1>
        <h3>Lorem, ipsum dolor sit amet consectetur adipisicing elit. Ratione, dolor! At maiores unde tempore, deleniti nihil molestiae commodi? Similique accusamus corporis fugiat voluptatum corrupti quis voluptates quidem veritatis suscipit iure.</h3>
    </div>
    <Footer profile={profile}/>
    </>
  )
}

export default About