
require("dotenv").config();
const authRoutes = require("./routes/authRoutes");

const express = require("express");
const cors = require("cors");
const userRoutes = require("./routes/userRoutes");
const imageRoutes = require("./routes/imageRoutes");
const notificationRoutes = require("./routes/notificationRoutes");

const app = express();


app.use(cors());
app.use(express.json());


app.get("/", (req, res) => {
    res.json({
        message: "Campus Facility Maintenance API is running."
    });
});

app.use("/api/users", userRoutes);
app.use("/api/auth", authRoutes);
app.use("/api/images", imageRoutes);
app.use("/api/notifications", notificationRoutes);

const PORT = process.env.PORT || 3000;

app.listen(PORT, "0.0.0.0", () => {
    console.log(`Server running on port ${PORT}`);
});
