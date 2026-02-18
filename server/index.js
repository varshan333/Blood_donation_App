const express = require('express')
const bodyParser = require('body-parser')
const fs = require('fs')
const path = require('path')

const app = express()
app.use(bodyParser.json())

// Configure Firebase Admin if service account present or USE_ADMIN=1
let admin = null
try {
  const serviceAccountPath = process.env.GOOGLE_APPLICATION_CREDENTIALS || path.join(__dirname, 'serviceAccountKey.json')
  if (fs.existsSync(serviceAccountPath) && (process.env.USE_ADMIN === '1' || process.env.USE_ADMIN === 'true')) {
    admin = require('firebase-admin')
    const serviceAccount = require(serviceAccountPath)
    admin.initializeApp({
      credential: admin.credential.cert(serviceAccount)
    })
    console.log('Firebase Admin initialized using', serviceAccountPath)
  }
} catch (e) {
  console.error('Failed to initialize Firebase Admin:', e.message)
}

// Legacy server key fallback
const fetch = require('node-fetch')
const LEGACY_FCM_URL = 'https://fcm.googleapis.com/fcm/send'
const SERVER_KEY = process.env.SERVER_KEY || ''

// Optional mapping of requestId -> targetToken for demo/testing
const tokensFile = path.join(__dirname, 'request_tokens.json')
function lookupTokenForRequest(requestId) {
  try {
    if (!fs.existsSync(tokensFile)) return null
    const data = JSON.parse(fs.readFileSync(tokensFile, 'utf8'))
    return data[requestId] || null
  } catch (e) {
    console.error('Error reading request tokens:', e.message)
    return null
  }
}

app.post('/api/notify_respond', async (req, res) => {
  const { requestId, responderToken, bloodGroup, patientName, targetToken } = req.body || {}

  if (!requestId && !targetToken) {
    return res.status(400).json({ error: 'requestId or targetToken is required' })
  }

  const toToken = targetToken || lookupTokenForRequest(requestId)
  if (!toToken) {
    return res.status(404).json({ error: 'Target token not found for given requestId' })
  }

  const title = 'Someone responded to your request'
  const body = `A responder has offered help for ${bloodGroup || 'the requested'} blood request` + (patientName ? ` (${patientName})` : '')

  try {
    if (admin) {
      const message = {
        token: toToken,
        data: {
          title,
          message: body,
          requestId: String(requestId || '')
        },
        notification: {
          title,
          body
        }
      }
      const resp = await admin.messaging().send(message)
      console.log('Sent via Admin:', resp)
      return res.json({ ok: true, method: 'admin', resp })
    }

    if (!SERVER_KEY) {
      return res.status(500).json({ error: 'No Firebase Admin configured and SERVER_KEY not set' })
    }

    const payload = {
      to: toToken,
      notification: {
        title,
        body
      },
      data: {
        title,
        message: body,
        requestId: String(requestId || '')
      }
    }

    const fcmResp = await fetch(LEGACY_FCM_URL, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `key=${SERVER_KEY}`
      },
      body: JSON.stringify(payload)
    })

    const fcmJson = await fcmResp.json()
    console.log('Sent via legacy API:', fcmJson)
    return res.json({ ok: true, method: 'legacy', fcmJson })
  } catch (e) {
    console.error('Error sending notification:', e.message)
    return res.status(500).json({ error: e.message })
  }
})

// Team Information Endpoints
const teamMembers = [
  {
    id: '2303917720521010',
    name: 'Akash Arjun',
    description: 'Akash Arjun is an enthusiastic developer who works in Android Studio and also focuses on building optimal solutions',
    expertise: 'Android Development',
    image: 'akash.jpg'
  },
  {
    id: '2303917720521166',
    name: 'Varshan AVK',
    description: 'Varshan is a passionate developer who loves challenges and is interested in solving real world problems',
    expertise: 'Full Stack Development',
    image: 'varshan.jpg'
  },
  {
    id: '2303917720521126',
    name: 'Sampath Ram',
    description: 'Sampath is an IT professional who works in major projects and is interested in doing frontend and UI parts',
    expertise: 'Frontend & UI Development',
    image: 'sampath.jpg'
  }
]

// About Us Page
app.get('/api/about-us', (req, res) => {
  res.json({
    title: 'About BDC',
    content: 'Blood Donation Center (BDC) is a community-driven platform dedicated to connecting blood donors with those in need. Our mission is to streamline the blood donation process and ensure that critical blood supplies are available when needed.',
    vision: 'To create a world where no one suffers from blood shortage',
    mission: 'To provide a seamless, efficient, and accessible platform for blood donation and procurement'
  })
})

// Team Details
app.get('/api/team-details', (req, res) => {
  res.json({
    title: 'Our Team',
    description: 'We are a dedicated team of professionals committed to making blood donation accessible and efficient for everyone.',
    teamSize: 3,
    foundedYear: 2023,
    members: teamMembers
  })
})

// Team Members List
app.get('/api/team-members', (req, res) => {
  res.json({
    title: 'Team Members',
    members: teamMembers.map(member => ({
      id: member.id,
      name: member.name,
      expertise: member.expertise
    }))
  })
})

// Team Member Details (Individual)
app.get('/api/team-members/:id', (req, res) => {
  const member = teamMembers.find(m => m.id === req.params.id)
  if (!member) {
    return res.status(404).json({ error: 'Team member not found' })
  }
  res.json(member)
})

// Project Description
app.get('/api/project-description', (req, res) => {
  res.json({
    title: 'Blood Donation Center (BDC)',
    shortDescription: 'A comprehensive blood donation management platform',
    fullDescription: 'Blood Donation Center (BDC) is an innovative mobile and web application designed to revolutionize the blood donation process. Our platform connects blood donors with recipients, healthcare facilities, and blood banks in real-time.',
    features: [
      'Real-time blood request matching',
      'Donor registration and management',
      'Push notifications for urgent requests',
      'Blood inventory tracking',
      'Request history and statistics',
      'Community-driven donation initiatives'
    ],
    technologies: [
      'Android (Native)',
      'Node.js Backend',
      'Firebase Notifications',
      'REST APIs'
    ],
    objectives: [
      'Reduce blood shortage and wastage',
      'Facilitate quick emergency responses',
      'Build a community of regular donors',
      'Streamline blood bank operations',
      'Save lives through efficient distribution'
    ]
  })
})

// Menu Endpoint - Main Navigation
app.get('/api/menu', (req, res) => {
  res.json({
    title: 'Menu',
    items: [
      {
        id: 1,
        label: 'About Us',
        endpoint: '/api/about-us',
        icon: 'info'
      },
      {
        id: 2,
        label: 'Team Details',
        endpoint: '/api/team-details',
        icon: 'people'
      },
      {
        id: 3,
        label: 'Team Members',
        endpoint: '/api/team-members',
        icon: 'group'
      },
      {
        id: 4,
        label: 'Project Description',
        endpoint: '/api/project-description',
        icon: 'description'
      }
    ]
  })
})

const port = process.env.PORT || 3000
app.listen(port, () => console.log(`BDC notify server running on port ${port}`))
