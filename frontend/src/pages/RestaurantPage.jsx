import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Container,
  Typography,
  Box,
  Grid,
  Paper,
  Button,
  CircularProgress,
  Chip,
  Rating,
  Divider,
  IconButton,
  Snackbar,
  Alert,
} from '@mui/material';
import { Add, Remove, ShoppingCart } from '@mui/icons-material';
import { restaurantAPI } from '../api/endpoints';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import { formatCurrency } from '../utils/helpers';

export default function RestaurantPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const { addToCart } = useCart();
  const [restaurant, setRestaurant] = useState(null);
  const [menuItems, setMenuItems] = useState({});
  const [loading, setLoading] = useState(true);
  const [quantities, setQuantities] = useState({});
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });

  useEffect(() => {
    fetchRestaurant();
  }, [id]);

  const fetchRestaurant = async () => {
    setLoading(true);
    try {
      const response = await restaurantAPI.getById(id);
      setRestaurant(response.data.data);
      
      const categories = response.data.data.categories || [];
      const itemsMap = {};
      categories.forEach(cat => {
        itemsMap[cat.id] = cat.items || [];
      });
      setMenuItems(itemsMap);
    } catch (error) {
      console.error('Error fetching restaurant:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleQuantityChange = (itemId, delta) => {
    setQuantities(prev => ({
      ...prev,
      [itemId]: Math.max(1, (prev[itemId] || 1) + delta),
    }));
  };

  const handleAddToCart = async (item) => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }

    const quantity = quantities[item.id] || 1;
    const success = await addToCart(item.id, quantity);
    
    if (success) {
      setSnackbar({ open: true, message: `${item.name} added to cart!`, severity: 'success' });
      setQuantities(prev => ({ ...prev, [item.id]: 1 }));
    } else {
      setSnackbar({ open: true, message: 'Failed to add item to cart', severity: 'error' });
    }
  };

  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
        <CircularProgress />
      </Box>
    );
  }

  if (!restaurant) {
    return (
      <Container sx={{ py: 8, textAlign: 'center' }}>
        <Typography variant="h5">Restaurant not found</Typography>
      </Container>
    );
  }

  return (
    <Box>
      <Box
        sx={{
          background: `linear-gradient(rgba(0,0,0,0.5), rgba(0,0,0,0.5)), url(${restaurant.imageUrl})`,
          backgroundSize: 'cover',
          backgroundPosition: 'center',
          color: 'white',
          py: 8,
        }}
      >
        <Container maxWidth="lg">
          <Typography variant="h3" fontWeight={700} gutterBottom>
            {restaurant.name}
          </Typography>
          <Typography variant="h6" sx={{ mb: 2 }}>
            {restaurant.cuisineType} • {restaurant.address}, {restaurant.city}
          </Typography>
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <Rating value={restaurant.rating} precision={0.1} readOnly />
            <Typography variant="body1">
              {restaurant.rating} ({restaurant.ratingCount} ratings)
            </Typography>
            <Chip label={restaurant.deliveryTimeMinutes + ' min'} />
            <Chip label={formatCurrency(restaurant.deliveryFee) + ' delivery'} />
          </Box>
          {restaurant.description && (
            <Typography variant="body1" sx={{ mt: 2, maxWidth: 600 }}>
              {restaurant.description}
            </Typography>
          )}
        </Container>
      </Box>

      <Container maxWidth="lg" sx={{ py: 4 }}>
        {restaurant.categories?.map((category) => (
          <Box key={category.id} sx={{ mb: 4 }}>
            <Typography variant="h5" fontWeight={600} gutterBottom>
              {category.name}
            </Typography>
            {category.description && (
              <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                {category.description}
              </Typography>
            )}
            <Divider sx={{ mb: 2 }} />

            <Grid container spacing={2}>
              {category.items?.map((item) => (
                <Grid item xs={12} md={6} key={item.id}>
                  <Paper
                    elevation={1}
                    sx={{
                      p: 2,
                      display: 'flex',
                      gap: 2,
                      '&:hover': { boxShadow: 3 },
                    }}
                  >
                    <Box sx={{ flex: 1 }}>
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 0.5 }}>
                        <Typography variant="subtitle1" fontWeight={600}>
                          {item.name}
                        </Typography>
                        <Chip
                          size="small"
                          label={item.isVeg ? 'VEG' : 'NON-VEG'}
                          color={item.isVeg ? 'success' : 'error'}
                          sx={{ height: 20, fontSize: '0.7rem' }}
                        />
                      </Box>
                      {item.description && (
                        <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
                          {item.description}
                        </Typography>
                      )}
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                        <Typography variant="subtitle1" color="primary.main" fontWeight={600}>
                          {formatCurrency(item.price)}
                        </Typography>
                        {item.rating > 0 && (
                          <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                            <Rating value={item.rating} precision={0.1} size="small" readOnly />
                            <Typography variant="caption" color="text.secondary">
                              ({item.ratingCount})
                            </Typography>
                          </Box>
                        )}
                      </Box>
                    </Box>

                    <Box sx={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 1 }}>
                      <Box
                        component="img"
                        src={item.imageUrl || 'https://via.placeholder.com/100'}
                        alt={item.name}
                        sx={{ width: 80, height: 80, objectFit: 'cover', borderRadius: 1 }}
                      />
                      {item.isAvailable ? (
                        <>
                          <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                            <IconButton
                              size="small"
                              onClick={() => handleQuantityChange(item.id, -1)}
                              disabled={!quantities[item.id] || quantities[item.id] <= 1}
                            >
                              <Remove />
                            </IconButton>
                            <Typography sx={{ minWidth: 24, textAlign: 'center' }}>
                              {quantities[item.id] || 1}
                            </Typography>
                            <IconButton
                              size="small"
                              onClick={() => handleQuantityChange(item.id, 1)}
                            >
                              <Add />
                            </IconButton>
                          </Box>
                          <Button
                            size="small"
                            variant="contained"
                            startIcon={<ShoppingCart />}
                            onClick={() => handleAddToCart(item)}
                          >
                            ADD
                          </Button>
                        </>
                      ) : (
                        <Chip label="Unavailable" color="error" size="small" />
                      )}
                    </Box>
                  </Paper>
                </Grid>
              ))}
            </Grid>
          </Box>
        ))}
      </Container>

      <Snackbar
        open={snackbar.open}
        autoHideDuration={3000}
        onClose={() => setSnackbar({ ...snackbar, open: false })}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
      >
        <Alert severity={snackbar.severity} sx={{ width: '100%' }}>
          {snackbar.message}
        </Alert>
      </Snackbar>
    </Box>
  );
}
