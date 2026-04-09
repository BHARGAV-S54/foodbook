import { Card, CardMedia, CardContent, Typography, Box, Chip, Rating } from '@mui/material';
import { AccessTime, AttachMoney } from '@mui/icons-material';
import { Link } from 'react-router-dom';
import { formatCurrency, getPriceRangeLabel } from '../../utils/helpers';

export default function RestaurantCard({ restaurant }) {
  return (
    <Card
      component={Link}
      to={`/restaurant/${restaurant.id}`}
      sx={{
        textDecoration: 'none',
        height: '100%',
        display: 'flex',
        flexDirection: 'column',
      }}
    >
      <CardMedia
        component="img"
        height="180"
        image={restaurant.imageUrl || 'https://via.placeholder.com/400x200?text=Restaurant'}
        alt={restaurant.name}
        sx={{ objectFit: 'cover' }}
      />
      <CardContent sx={{ flexGrow: 1, display: 'flex', flexDirection: 'column' }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 1 }}>
          <Typography variant="h6" component="h3" noWrap sx={{ fontWeight: 600, maxWidth: '70%' }}>
            {restaurant.name}
          </Typography>
          <Chip
            size="small"
            label={getPriceRangeLabel(restaurant.priceRange)}
            color="success"
            sx={{ fontWeight: 600 }}
          />
        </Box>

        <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
          {restaurant.cuisineType}
        </Typography>

        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
          <Rating value={restaurant.rating} precision={0.1} size="small" readOnly />
          <Typography variant="body2" color="text.secondary">
            ({restaurant.ratingCount})
          </Typography>
        </Box>

        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mt: 'auto' }}>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
            <AccessTime fontSize="small" sx={{ color: 'text.secondary' }} />
            <Typography variant="body2" color="text.secondary">
              {restaurant.deliveryTimeMinutes} min
            </Typography>
          </Box>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
            <AttachMoney fontSize="small" sx={{ color: 'text.secondary' }} />
            <Typography variant="body2" color="text.secondary">
              {formatCurrency(restaurant.deliveryFee)} delivery
            </Typography>
          </Box>
        </Box>
      </CardContent>
    </Card>
  );
}
