import { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import {
  Container,
  Typography,
  Box,
  Grid,
  TextField,
  MenuItem,
  CircularProgress,
  Chip,
  Button,
} from '@mui/material';
import { restaurantAPI } from '../api/endpoints';
import RestaurantCard from '../components/restaurant/RestaurantCard';

export default function HomePage() {
  const [searchParams] = useSearchParams();
  const searchQuery = searchParams.get('search') || '';
  const [restaurants, setRestaurants] = useState([]);
  const [cuisines, setCuisines] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [selectedCuisine, setSelectedCuisine] = useState('');
  const [sortBy, setSortBy] = useState('rating');

  useEffect(() => {
    fetchCuisines();
  }, []);

  useEffect(() => {
    fetchRestaurants();
  }, [page, sortBy, selectedCuisine, searchQuery]);

  const fetchCuisines = async () => {
    try {
      const response = await restaurantAPI.getCuisines();
      setCuisines(response.data.data || []);
    } catch (error) {
      console.error('Error fetching cuisines:', error);
    }
  };

  const fetchRestaurants = async () => {
    setLoading(true);
    try {
      let response;
      if (searchQuery) {
        response = await restaurantAPI.search(searchQuery, page, 12);
      } else if (selectedCuisine) {
        response = await restaurantAPI.getByCuisine(selectedCuisine, page, 12);
      } else {
        response = await restaurantAPI.getAll({ page, size: 12, sortBy });
      }
      setRestaurants(response.data.data?.content || []);
      setTotalPages(response.data.data?.totalPages || 0);
    } catch (error) {
      console.error('Error fetching restaurants:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box>
      <Box
        sx={{
          background: 'linear-gradient(135deg, #FF5722 0%, #FF7B54 100%)',
          color: 'white',
          py: 8,
          mb: 4,
        }}
      >
        <Container maxWidth="lg">
          <Typography variant="h3" fontWeight={700} gutterBottom>
            {searchQuery ? `Results for "${searchQuery}"` : 'Discover restaurants near you'}
          </Typography>
          <Typography variant="h6" sx={{ opacity: 0.9 }}>
            Order from the best local restaurants with easy, contactless delivery
          </Typography>
        </Container>
      </Box>

      <Container maxWidth="lg" sx={{ pb: 6 }}>
        <Box sx={{ display: 'flex', gap: 2, mb: 4, flexWrap: 'wrap', alignItems: 'center' }}>
          <TextField
            select
            label="Sort by"
            value={sortBy}
            onChange={(e) => { setSortBy(e.target.value); setPage(0); }}
            sx={{ minWidth: 150 }}
            size="small"
          >
            <MenuItem value="rating">Rating</MenuItem>
            <MenuItem value="deliveryTimeMinutes">Delivery Time</MenuItem>
            <MenuItem value="name">Name</MenuItem>
          </TextField>

          <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap' }}>
            <Chip
              label="All"
              onClick={() => { setSelectedCuisine(''); setPage(0); }}
              color={selectedCuisine === '' ? 'primary' : 'default'}
              variant={selectedCuisine === '' ? 'filled' : 'outlined'}
            />
            {cuisines.map((cuisine) => (
              <Chip
                key={cuisine}
                label={cuisine}
                onClick={() => { setSelectedCuisine(cuisine); setPage(0); }}
                color={selectedCuisine === cuisine ? 'primary' : 'default'}
                variant={selectedCuisine === cuisine ? 'filled' : 'outlined'}
              />
            ))}
          </Box>
        </Box>

        {loading ? (
          <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
            <CircularProgress />
          </Box>
        ) : restaurants.length === 0 ? (
          <Box sx={{ textAlign: 'center', py: 8 }}>
            <Typography variant="h5" color="text.secondary">
              No restaurants found
            </Typography>
            <Button
              variant="contained"
              sx={{ mt: 2 }}
              onClick={() => {
                setSelectedCuisine('');
                setSearchQuery('');
                window.history.pushState({}, '', '/');
              }}
            >
              Clear filters
            </Button>
          </Box>
        ) : (
          <>
            <Grid container spacing={3}>
              {restaurants.map((restaurant) => (
                <Grid item key={restaurant.id} xs={12} sm={6} md={4} lg={3}>
                  <RestaurantCard restaurant={restaurant} />
                </Grid>
              ))}
            </Grid>

            {totalPages > 1 && (
              <Box sx={{ display: 'flex', justifyContent: 'center', gap: 2, mt: 4 }}>
                <Button
                  disabled={page === 0}
                  onClick={() => setPage(page - 1)}
                  variant="outlined"
                >
                  Previous
                </Button>
                <Typography sx={{ display: 'flex', alignItems: 'center' }}>
                  Page {page + 1} of {totalPages}
                </Typography>
                <Button
                  disabled={page >= totalPages - 1}
                  onClick={() => setPage(page + 1)}
                  variant="outlined"
                >
                  Next
                </Button>
              </Box>
            )}
          </>
        )}
      </Container>
    </Box>
  );
}
