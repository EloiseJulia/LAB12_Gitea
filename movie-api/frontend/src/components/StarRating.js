import React from 'react';
import { FaStar } from 'react-icons/fa'; // We'll need to install react-icons

const StarRating = ({ rating, setRating, editable = false }) => {
  const stars = [...Array(5)].map((_, index) => {
    const currentRating = index + 1;
    return (
      <label key={index}>
        <input
          type="radio"
          name="rating"
          value={currentRating}
          onClick={() => editable && setRating(currentRating)}
          disabled={!editable}
        />
        <FaStar
          className="star"
          color={currentRating <= rating ? "#ffc107" : "#e4e5e9"}
          size={20}
        />
      </label>
    );
  });

  return <div className="star-rating">{stars}</div>;
};

export default StarRating;
