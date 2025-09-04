import json
from channels.generic.websocket import AsyncWebsocketConsumer
from channels.db import database_sync_to_async
from .models import Message
from .auth_utils import get_user_from_token
from datetime import datetime

class ChatConsumer(AsyncWebsocketConsumer):
    async def connect(self):
        self.room_name = 'global_chat'
        self.room_group_name = f'chat_{self.room_name}'
        
        # 從查詢參數獲取JWT token
        query_string = self.scope['query_string'].decode()
        token = None
        if 'token=' in query_string:
            token = query_string.split('token=')[1].split('&')[0] if '&' in query_string else query_string.split('token=')[1]
        
        if token:
            self.user = await get_user_from_token(token)
            if self.user:
                await self.channel_layer.group_add(
                    self.room_group_name,
                    self.channel_name
                )
                await self.accept()
                
                # 通知所有用戶有新用戶加入
                await self.channel_layer.group_send(
                    self.room_group_name,
                    {
                        'type': 'user_join',
                        'user': self.user.username,
                        'user_id': self.user.id
                    }
                )
                return
        
        await self.close(code=4001)

    async def disconnect(self, close_code):
        if hasattr(self, 'user') and hasattr(self, 'room_group_name'):
            await self.channel_layer.group_send(
                self.room_group_name,
                {
                    'type': 'user_leave',
                    'user': self.user.username,
                    'user_id': self.user.id
                }
            )
            await self.channel_layer.group_discard(
                self.room_group_name,
                self.channel_name
            )

    async def receive(self, text_data):
        try:
            data = json.loads(text_data)
            message_type = data.get('type')
            
            if message_type == 'chat_message':
                content = data.get('content', '').strip()
                if content:
                    await self.save_message(content)
                    
                    await self.channel_layer.group_send(
                        self.room_group_name,
                        {
                            'type': 'chat_message',
                            'message': content,
                            'user': self.user.username,
                            'user_id': self.user.id,
                            'timestamp': datetime.now().isoformat()
                        }
                    )
        except json.JSONDecodeError:
            await self.send(text_data=json.dumps({
                'type': 'error',
                'message': '無效的JSON格式'
            }))

    async def chat_message(self, event):
        await self.send(text_data=json.dumps({
            'type': 'chat_message',
            'id': event.get('message_id'),
            'message': event['message'],
            'user': event['user'],
            'user_id': event['user_id'],
            'timestamp': event['timestamp']
        }))

    async def user_join(self, event):
        await self.send(text_data=json.dumps({
            'type': 'user_join',
            'user': event['user'],
            'user_id': event['user_id'],
            'timestamp': datetime.now().isoformat()
        }))

    async def user_leave(self, event):
        await self.send(text_data=json.dumps({
            'type': 'user_leave',
            'user': event['user'],
            'user_id': event['user_id'],
            'timestamp': datetime.now().isoformat()
        }))

    @database_sync_to_async
    def save_message(self, content):
        message = Message.objects.create(
            sender=self.user,
            content=content
        )
        return message.id