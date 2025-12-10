import React, { useState } from 'react';
import { addRating } from '../services/api';
import StarRating from './StarRating'; // Import StarRating component
import toast from 'react-hot-toast'; // Import toast

const AddRatingForm = ({ movieId, onRatingAdded }) => {
    const [stars, setStars] = useState(5);
    const [comment, setComment] = useState('');
    const [loading, setLoading] = useState(false); // Add loading state

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true); // Set loading to true on submit

        // Simple validation
        if (stars < 1 || stars > 5) {
            toast.error('Stars must be between 1 and 5.');
            setLoading(false);
            return;
        }

        try {
            const username = "user"; // Placeholder, ideally from logged-in user context
            
            const ratingData = {
                movieId,
                userName: username,
                stars: parseInt(stars, 10),
                comment,
            };
            
            await addRating(ratingData);
            toast.success('Thank you for your rating!');
            setStars(5);
            setComment('');
            if (onRatingAdded) {
                onRatingAdded(); // Callback to refresh the ratings list
            }
        } catch (err) {
            toast.error('Failed to submit rating. You may have already rated this movie or there was a server error.');
        } finally {
            setLoading(false); // Set loading to false after request
        }
    };

    return (
        <div className="add-rating-form">
            <h3>Add Your Rating</h3>
            <form onSubmit={handleSubmit}>
                <div className="form-group">
                    <label>Stars</label>
                    <StarRating rating={stars} setRating={setStars} editable={true} />
                </div>
                <div className="form-group">
                    <label>Comment</label>
                    <textarea
                        value={comment}
                        onChange={(e) => setComment(e.target.value)}
                        placeholder="What did you think?"
                    />
                </div>
                <button type="submit" disabled={loading}>
                    {loading ? 'Submitting...' : 'Submit Rating'}
                </button>
            </form>
        </div>
    );
};

export default AddRatingForm;
