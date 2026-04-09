import { Box, Typography, TextField, Button, IconButton, Chip, Paper } from '@mui/material';
import { Add, Remove, Delete } from '@mui/icons-material';

export default function CartItemCard({ item, onUpdate, onRemove }) {
  return (
    <Paper elevation={0} sx={{ p: 2, mb: 2, border: '1px solid', borderColor: 'divider' }}>
      <Box sx={{ display: 'flex', gap: 2 }}>
        <Box
          component="img"
          src={item.imageUrl || 'https://via.placeholder.com/80'}
          alt={item.name}
          sx={{ width: 80, height: 80, objectFit: 'cover', borderRadius: 1 }}
        />
        
        <Box sx={{ flex: 1 }}>
          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <Typography variant="subtitle1" fontWeight={600}>
              {item.name}
            </Typography>
            <IconButton size="small" onClick={() => onRemove(item.id)}>
              <Delete fontSize="small" />
            </IconButton>
          </Box>

          {item.description && (
            <Typography variant="body2" color="text.secondary" sx={{ mb: 1, display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
              {item.description}
            </Typography>
          )}

          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <Typography variant="subtitle1" color="primary.main" fontWeight={600}>
              ${item.price.toFixed(2)} x {item.quantity} = ${item.itemTotal.toFixed(2)}
            </Typography>

            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
              <IconButton
                size="small"
                onClick={() => onUpdate(item.id, item.quantity - 1)}
                disabled={item.quantity <= 1}
              >
                <Remove />
              </IconButton>
              <Typography variant="subtitle1" sx={{ minWidth: 24, textAlign: 'center' }}>
                {item.quantity}
              </Typography>
              <IconButton
                size="small"
                onClick={() => onUpdate(item.id, item.quantity + 1)}
              >
                <Add />
              </IconButton>
            </Box>
          </Box>
        </Box>
      </Box>
    </Paper>
  );
}
