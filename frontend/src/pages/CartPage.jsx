import { useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  Container,
  Typography,
  Box,
  Paper,
  Button,
  Divider,
  CircularProgress,
} from '@mui/material';
import { ShoppingCart, ArrowBack } from '@mui/icons-material';
import { useCart } from '../context/CartContext';
import CartItemCard from '../components/cart/CartItemCard';
import { formatCurrency } from '../utils/helpers';

export default function CartPage() {
  const { cart, isLoading, fetchCart, updateCartItem, removeFromCart } = useCart();
  const navigate = useNavigate();

  useEffect(() => {
    fetchCart();
  }, [fetchCart]);

  const handleUpdateItem = async (itemId, quantity) => {
    await updateCartItem(itemId, quantity);
  };

  const handleRemoveItem = async (itemId) => {
    await removeFromCart(itemId);
  };

  if (isLoading && !cart) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
        <CircularProgress />
      </Box>
    );
  }

  if (!cart || !cart.items || cart.items.length === 0) {
    return (
      <Container maxWidth="md" sx={{ py: 8, textAlign: 'center' }}>
        <ShoppingCart sx={{ fontSize: 80, color: 'text.secondary', mb: 2 }} />
        <Typography variant="h5" gutterBottom>
          Your cart is empty
        </Typography>
        <Typography variant="body1" color="text.secondary" sx={{ mb: 4 }}>
          Add items from a restaurant to start your order
        </Typography>
        <Button
          variant="contained"
          size="large"
          component={Link}
          to="/"
        >
          Browse Restaurants
        </Button>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      <Button
        startIcon={<ArrowBack />}
        onClick={() => navigate(-1)}
        sx={{ mb: 2 }}
      >
        Back
      </Button>

      <Typography variant="h4" fontWeight={600} gutterBottom>
        Your Cart
      </Typography>

      <Typography variant="body1" color="text.secondary" sx={{ mb: 3 }}>
        {cart.restaurantName}
      </Typography>

      <Box sx={{ display: 'flex', gap: 4, flexDirection: { xs: 'column', md: 'row' } }}>
        <Box sx={{ flex: 1 }}>
          {cart.items.map((item) => (
            <CartItemCard
              key={item.id}
              item={item}
              onUpdate={handleUpdateItem}
              onRemove={handleRemoveItem}
            />
          ))}
        </Box>

        <Paper elevation={2} sx={{ p: 3, minWidth: { xs: '100%', md: 350 } }}>
          <Typography variant="h6" fontWeight={600} gutterBottom>
            Order Summary
          </Typography>
          <Divider sx={{ my: 2 }} />

          <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
            <Typography>Subtotal</Typography>
            <Typography>{formatCurrency(cart.subtotal)}</Typography>
          </Box>

          <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
            <Typography>Delivery Fee</Typography>
            <Typography>{formatCurrency(cart.deliveryFee)}</Typography>
          </Box>

          <Divider sx={{ my: 2 }} />

          <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 3 }}>
            <Typography variant="h6" fontWeight={600}>Total</Typography>
            <Typography variant="h6" fontWeight={600} color="primary.main">
              {formatCurrency(cart.total)}
            </Typography>
          </Box>

          <Button
            variant="contained"
            fullWidth
            size="large"
            onClick={() => navigate('/checkout')}
          >
            Proceed to Checkout
          </Button>
        </Paper>
      </Box>
    </Container>
  );
}
