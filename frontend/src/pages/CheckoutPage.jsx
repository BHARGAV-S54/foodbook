import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Container,
  Typography,
  Box,
  Paper,
  Button,
  Divider,
  TextField,
  CircularProgress,
  Alert,
  RadioGroup,
  FormControlLabel,
  Radio,
  Grid,
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
} from '@mui/material';
import { Add, Delete } from '@mui/icons-material';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import { addressAPI, orderAPI, promoAPI } from '../api/endpoints';
import { formatCurrency } from '../utils/helpers';

export default function CheckoutPage() {
  const navigate = useNavigate();
  const { cart, fetchCart } = useCart();
  const { user } = useAuth();
  const [addresses, setAddresses] = useState([]);
  const [selectedAddress, setSelectedAddress] = useState(null);
  const [loading, setLoading] = useState(false);
  const [addressesLoading, setAddressesLoading] = useState(true);
  const [paymentMethod, setPaymentMethod] = useState('COD');
  const [promoCode, setPromoCode] = useState('');
  const [promoDiscount, setPromoDiscount] = useState(0);
  const [promoError, setPromoError] = useState('');
  const [newAddress, setNewAddress] = useState({ label: '', streetAddress: '', city: '', state: '', zipCode: '' });
  const [showAddressDialog, setShowAddressDialog] = useState(false);

  useEffect(() => {
    fetchAddresses();
    fetchCart();
  }, []);

  const fetchAddresses = async () => {
    try {
      const response = await addressAPI.getAll();
      const addressList = response.data.data || [];
      setAddresses(addressList);
      const defaultAddr = addressList.find(a => a.isDefault) || addressList[0];
      if (defaultAddr) {
        setSelectedAddress(defaultAddr.id);
      }
    } catch (error) {
      console.error('Error fetching addresses:', error);
    } finally {
      setAddressesLoading(false);
    }
  };

  const handleAddAddress = async () => {
    try {
      const response = await addressAPI.create(newAddress);
      setAddresses([...addresses, response.data.data]);
      setSelectedAddress(response.data.data.id);
      setShowAddressDialog(false);
      setNewAddress({ label: '', streetAddress: '', city: '', state: '', zipCode: '' });
    } catch (error) {
      console.error('Error adding address:', error);
    }
  };

  const handleApplyPromo = async () => {
    if (!promoCode.trim()) return;
    try {
      const response = await promoAPI.validate(promoCode, cart?.subtotal);
      if (response.data.success && response.data.data.valid) {
        setPromoDiscount(response.data.data.calculatedDiscount);
        setPromoError('');
      } else {
        setPromoError(response.data.message || 'Invalid promo code');
      }
    } catch (error) {
      setPromoError('Invalid promo code');
    }
  };

  const handlePlaceOrder = async () => {
    if (!selectedAddress) {
      alert('Please select a delivery address');
      return;
    }

    setLoading(true);
    try {
      const orderData = {
        deliveryAddressId: selectedAddress,
        paymentMethod: paymentMethod.toUpperCase(),
        promoCode: promoDiscount > 0 ? promoCode : null,
      };

      const response = await orderAPI.create(orderData);
      navigate(`/orders/${response.data.data.id}`);
    } catch (error) {
      console.error('Error placing order:', error);
      alert(error.response?.data?.message || 'Failed to place order');
    } finally {
      setLoading(false);
    }
  };

  if (addressesLoading || !cart) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
        <CircularProgress />
      </Box>
    );
  }

  if (!cart.items || cart.items.length === 0) {
    return (
      <Container sx={{ py: 8, textAlign: 'center' }}>
        <Typography variant="h5" gutterBottom>
          Your cart is empty
        </Typography>
        <Button variant="contained" onClick={() => navigate('/')}>
          Browse Restaurants
        </Button>
      </Container>
    );
  }

  const subtotal = cart.subtotal;
  const deliveryFee = cart.deliveryFee;
  const discount = promoDiscount;
  const total = subtotal + deliveryFee - discount;

  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      <Typography variant="h4" fontWeight={600} gutterBottom>
        Checkout
      </Typography>

      <Grid container spacing={4}>
        <Grid item xs={12} md={8}>
          <Paper sx={{ p: 3, mb: 3 }}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
              <Typography variant="h6" fontWeight={600}>
                Delivery Address
              </Typography>
              <Button startIcon={<Add />} onClick={() => setShowAddressDialog(true)}>
                Add New
              </Button>
            </Box>

            {addresses.length === 0 ? (
              <Alert severity="info">
                Please add a delivery address
              </Alert>
            ) : (
              <RadioGroup value={selectedAddress} onChange={(e) => setSelectedAddress(Number(e.target.value))}>
                {addresses.map((addr) => (
                  <Paper
                    key={addr.id}
                    elevation={0}
                    sx={{
                      p: 2,
                      mb: 1,
                      border: '1px solid',
                      borderColor: selectedAddress === addr.id ? 'primary.main' : 'divider',
                      borderRadius: 2,
                    }}
                  >
                    <FormControlLabel
                      value={addr.id}
                      control={<Radio />}
                      label={
                        <Box>
                          <Typography fontWeight={600}>
                            {addr.label}
                            {addr.isDefault && <Chip label="Default" size="small" sx={{ ml: 1 }} />}
                          </Typography>
                          <Typography variant="body2" color="text.secondary">
                            {addr.streetAddress}, {addr.city}, {addr.state} {addr.zipCode}
                          </Typography>
                        </Box>
                      }
                      sx={{ width: '100%', m: 0 }}
                    />
                  </Paper>
                ))}
              </RadioGroup>
            )}
          </Paper>

          <Paper sx={{ p: 3, mb: 3 }}>
            <Typography variant="h6" fontWeight={600} gutterBottom>
              Payment Method
            </Typography>
            <RadioGroup value={paymentMethod} onChange={(e) => setPaymentMethod(e.target.value)}>
              <FormControlLabel
                value="COD"
                control={<Radio />}
                label="Cash on Delivery"
              />
              <FormControlLabel
                value="ONLINE"
                control={<Radio />}
                label="Online Payment (Demo)"
              />
            </RadioGroup>
          </Paper>

          <Paper sx={{ p: 3 }}>
            <Typography variant="h6" fontWeight={600} gutterBottom>
              Order Items
            </Typography>
            {cart.items.map((item) => (
              <Box key={item.id} sx={{ display: 'flex', justifyContent: 'space-between', py: 1 }}>
                <Typography>
                  {item.name} x {item.quantity}
                </Typography>
                <Typography>{formatCurrency(item.itemTotal)}</Typography>
              </Box>
            ))}
          </Paper>
        </Grid>

        <Grid item xs={12} md={4}>
          <Paper sx={{ p: 3, position: 'sticky', top: 80 }}>
            <Typography variant="h6" fontWeight={600} gutterBottom>
              Order Summary
            </Typography>

            <Box sx={{ mb: 2 }}>
              <TextField
                fullWidth
                size="small"
                placeholder="Promo code"
                value={promoCode}
                onChange={(e) => setPromoCode(e.target.value)}
                disabled={promoDiscount > 0}
              />
              {promoDiscount > 0 ? (
                <Typography color="success.main" variant="body2" sx={{ mt: 1 }}>
                  Promo applied! -{formatCurrency(promoDiscount)}
                </Typography>
              ) : (
                <Button onClick={handleApplyPromo} sx={{ mt: 1 }}>
                  Apply
                </Button>
              )}
              {promoError && (
                <Typography color="error" variant="body2" sx={{ mt: 1 }}>
                  {promoError}
                </Typography>
              )}
            </Box>

            <Divider sx={{ my: 2 }} />

            <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
              <Typography>Subtotal</Typography>
              <Typography>{formatCurrency(subtotal)}</Typography>
            </Box>

            <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
              <Typography>Delivery Fee</Typography>
              <Typography>{formatCurrency(deliveryFee)}</Typography>
            </Box>

            {discount > 0 && (
              <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                <Typography color="success.main">Discount</Typography>
                <Typography color="success.main">-{formatCurrency(discount)}</Typography>
              </Box>
            )}

            <Divider sx={{ my: 2 }} />

            <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 3 }}>
              <Typography variant="h6" fontWeight={600}>Total</Typography>
              <Typography variant="h6" fontWeight={600} color="primary.main">
                {formatCurrency(total)}
              </Typography>
            </Box>

            <Button
              variant="contained"
              fullWidth
              size="large"
              onClick={handlePlaceOrder}
              disabled={loading || !selectedAddress}
            >
              {loading ? <CircularProgress size={24} /> : 'Place Order'}
            </Button>
          </Paper>
        </Grid>
      </Grid>

      <Dialog open={showAddressDialog} onClose={() => setShowAddressDialog(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Add New Address</DialogTitle>
        <DialogContent>
          <TextField
            fullWidth
            label="Label (Home, Work, etc.)"
            value={newAddress.label}
            onChange={(e) => setNewAddress({ ...newAddress, label: e.target.value })}
            margin="normal"
          />
          <TextField
            fullWidth
            label="Street Address"
            value={newAddress.streetAddress}
            onChange={(e) => setNewAddress({ ...newAddress, streetAddress: e.target.value })}
            margin="normal"
          />
          <Box sx={{ display: 'flex', gap: 2 }}>
            <TextField
              fullWidth
              label="City"
              value={newAddress.city}
              onChange={(e) => setNewAddress({ ...newAddress, city: e.target.value })}
              margin="normal"
            />
            <TextField
              fullWidth
              label="State"
              value={newAddress.state}
              onChange={(e) => setNewAddress({ ...newAddress, state: e.target.value })}
              margin="normal"
            />
          </Box>
          <TextField
            fullWidth
            label="ZIP Code"
            value={newAddress.zipCode}
            onChange={(e) => setNewAddress({ ...newAddress, zipCode: e.target.value })}
            margin="normal"
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setShowAddressDialog(false)}>Cancel</Button>
          <Button
            variant="contained"
            onClick={handleAddAddress}
            disabled={!newAddress.label || !newAddress.streetAddress || !newAddress.city}
          >
            Add Address
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
}
