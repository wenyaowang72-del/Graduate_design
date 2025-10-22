import PropTypes from "prop-types";
import React from "react";
import "./style.css";

export const Avatar = ({
  className,
  icon = "https://c.animaapp.com/xvgm8VoP/img/-icon--1.svg",
  borderClassName,
  badgeClassName,
}) => {
  return (
    <div className={`avatar ${className}`}>
      <img className="icon" alt="Icon" src={icon} />
      <div className={`border ${borderClassName}`}>
        <div className={`badge ${badgeClassName}`}>
          <div className="min-width" />
        </div>
      </div>
    </div>
  );
};

Avatar.propTypes = {
  icon: PropTypes.string,
};
