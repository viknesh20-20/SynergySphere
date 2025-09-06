import { useState, useRef, useEffect } from 'react'
import { Send, Hash, Users, Smile } from 'lucide-react'

export function ChatPage() {
  const [message, setMessage] = useState('')
  const [selectedChannel, setSelectedChannel] = useState('general')
  const messagesEndRef = useRef<HTMLDivElement>(null)

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }

  useEffect(() => {
    scrollToBottom()
  }, [])

  // Mock data for demonstration
  const channels = [
    { id: 'general', name: 'general', type: 'public', memberCount: 12 },
    { id: 'development', name: 'development', type: 'public', memberCount: 8 },
    { id: 'design', name: 'design', type: 'public', memberCount: 4 },
    { id: 'random', name: 'random', type: 'public', memberCount: 15 },
  ]

  const messages = [
    {
      id: '1',
      sender: 'John Doe',
      content: 'Hey everyone! How is the project coming along?',
      timestamp: '10:30 AM',
      avatar: 'JD',
    },
    {
      id: '2',
      sender: 'Jane Smith',
      content: 'Great progress on the frontend! The new dashboard looks amazing.',
      timestamp: '10:32 AM',
      avatar: 'JS',
    },
    {
      id: '3',
      sender: 'Mike Johnson',
      content: 'I just pushed the latest API changes. Please test when you get a chance.',
      timestamp: '10:35 AM',
      avatar: 'MJ',
    },
    {
      id: '4',
      sender: 'Sarah Wilson',
      content: 'The CI/CD pipeline is now working perfectly! 🎉',
      timestamp: '10:40 AM',
      avatar: 'SW',
    },
    {
      id: '5',
      sender: 'You',
      content: 'Awesome work everyone! Let\'s keep this momentum going.',
      timestamp: '10:42 AM',
      avatar: 'YU',
      isOwn: true,
    },
  ]

  const handleSendMessage = (e: React.FormEvent) => {
    e.preventDefault()
    if (message.trim()) {
      // Here you would typically send the message via WebSocket
      console.log('Sending message:', message)
      setMessage('')
    }
  }

  return (
    <div className="flex h-[calc(100vh-8rem)] bg-white rounded-lg shadow border border-gray-200">
      {/* Sidebar */}
      <div className="w-64 bg-gray-50 border-r border-gray-200 flex flex-col">
        <div className="p-4 border-b border-gray-200">
          <h2 className="text-lg font-semibold text-gray-900">Channels</h2>
        </div>
        
        <div className="flex-1 overflow-y-auto">
          <div className="p-2">
            {channels.map((channel) => (
              <button
                key={channel.id}
                onClick={() => setSelectedChannel(channel.id)}
                className={`w-full flex items-center px-3 py-2 text-left rounded-md text-sm transition-colors ${
                  selectedChannel === channel.id
                    ? 'bg-blue-100 text-blue-700'
                    : 'text-gray-700 hover:bg-gray-100'
                }`}
              >
                <Hash className="h-4 w-4 mr-2" />
                <span className="flex-1">{channel.name}</span>
                <span className="text-xs text-gray-500">{channel.memberCount}</span>
              </button>
            ))}
          </div>
        </div>

        <div className="p-4 border-t border-gray-200">
          <div className="flex items-center text-sm text-gray-600">
            <Users className="h-4 w-4 mr-2" />
            <span>{channels.find(c => c.id === selectedChannel)?.memberCount} members online</span>
          </div>
        </div>
      </div>

      {/* Main Chat Area */}
      <div className="flex-1 flex flex-col">
        {/* Chat Header */}
        <div className="p-4 border-b border-gray-200 bg-white">
          <div className="flex items-center justify-between">
            <div className="flex items-center">
              <Hash className="h-5 w-5 text-gray-400 mr-2" />
              <h1 className="text-lg font-semibold text-gray-900">
                {channels.find(c => c.id === selectedChannel)?.name}
              </h1>
            </div>
            <div className="flex items-center space-x-2">
              <span className="text-sm text-gray-500">
                {channels.find(c => c.id === selectedChannel)?.memberCount} members
              </span>
            </div>
          </div>
        </div>

        {/* Messages */}
        <div className="flex-1 overflow-y-auto p-4 space-y-4">
          {messages.map((msg) => (
            <div
              key={msg.id}
              className={`flex items-start space-x-3 ${
                msg.isOwn ? 'flex-row-reverse space-x-reverse' : ''
              }`}
            >
              <div className="flex-shrink-0">
                <div className={`h-8 w-8 rounded-full flex items-center justify-center text-sm font-medium ${
                  msg.isOwn ? 'bg-blue-500 text-white' : 'bg-gray-300 text-gray-700'
                }`}>
                  {msg.avatar}
                </div>
              </div>
              <div className={`flex-1 ${msg.isOwn ? 'text-right' : ''}`}>
                <div className="flex items-center space-x-2">
                  <span className="text-sm font-medium text-gray-900">{msg.sender}</span>
                  <span className="text-xs text-gray-500">{msg.timestamp}</span>
                </div>
                <div className={`mt-1 p-3 rounded-lg max-w-xs ${
                  msg.isOwn
                    ? 'bg-blue-500 text-white ml-auto'
                    : 'bg-gray-100 text-gray-900'
                }`}>
                  <p className="text-sm">{msg.content}</p>
                </div>
              </div>
            </div>
          ))}
          <div ref={messagesEndRef} />
        </div>

        {/* Message Input */}
        <div className="p-4 border-t border-gray-200 bg-white">
          <form onSubmit={handleSendMessage} className="flex items-center space-x-2">
            <div className="flex-1 relative">
              <input
                type="text"
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                placeholder={`Message #${selectedChannel}`}
                className="w-full px-4 py-2 pr-12 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              />
              <button
                type="button"
                className="absolute right-3 top-1/2 transform -translate-y-1/2 text-gray-400 hover:text-gray-600"
              >
                <Smile className="h-5 w-5" />
              </button>
            </div>
            <button
              type="submit"
              disabled={!message.trim()}
              className="p-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <Send className="h-5 w-5" />
            </button>
          </form>
        </div>
      </div>
    </div>
  )
}
