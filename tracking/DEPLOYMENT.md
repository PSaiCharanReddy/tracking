# Deploying PerishLine to Render

This guide explains how to deploy the PerishLine inventory tracking application to Render.

## Prerequisites

- A GitHub account
- A Render account (free tier available at https://render.com)
- Git installed locally

## Step 1: Prepare Your Repository

1. Initialize git repository (if not already done):
```bash
cd /Users/saicharan/Desktop/tracker/tracking
git init
git add .
git commit -m "Initial commit - PerishLine tracking system"
```

2. Create a new repository on GitHub and push your code:
```bash
git remote add origin https://github.com/YOUR_USERNAME/perishline-tracker.git
git branch -M main
git push -u origin main
```

## Step 2: Create PostgreSQL Database on Render

1. Log in to your Render dashboard (https://dashboard.render.com)
2. Click "New +" and select "PostgreSQL"
3. Configure the database:
   - **Name**: `perishline-db`
   - **Database**: `tracking`
   - **User**: (auto-generated)
   - **Region**: Choose closest to your users
   - **Plan**: Free tier is sufficient for testing
4. Click "Create Database"
5. Wait for the database to provision (2-3 minutes)
6. Copy the "Internal Database URL" - you'll need this later

## Step 3: Deploy Web Service on Render

1. In Render dashboard, click "New +" and select "Web Service"
2. Connect your GitHub repository:
   - Click "Connect account" if first time
   - Select your `perishline-tracker` repository
3. Configure the web service:

   **Basic Settings:**
   - **Name**: `perishline-tracker`
   - **Region**: Same as your database
   - **Branch**: `main`
   - **Root Directory**: `tracking` (if your tracking folder is in root, otherwise leave empty)
   - **Runtime**: `Java`
   - **Build Command**: 
     ```
     ./mvnw clean package -DskipTests
     ```
   - **Start Command**: 
     ```
     java -jar target/tracking-0.0.1-SNAPSHOT.jar
     ```

4. **Environment Variables** - Add these (click "Add Environment Variable"):

   | Key | Value |
   |-----|-------|
   | `DATABASE_URL` | Paste the Internal Database URL from Step 2 |
   | `SPRING_PROFILE` | `production` |
   | `DDL_AUTO` | `update` |
   | `H2_CONSOLE_ENABLED` | `false` |
   | `DATABASE_DRIVER` | `org.postgresql.Driver` |
   | `DATABASE_PLATFORM` | `org.hibernate.dialect.PostgreSQLDialect` |
   | `ADMIN_USERNAME` | Choose your admin username |
   | `ADMIN_PASSWORD` | Choose a strong password |

5. **Advanced Settings:**
   - **Auto-Deploy**: Yes (recommended)
   - **Health Check Path**: `/api/stores`

6. Click "Create Web Service"

## Step 4: Wait for Deployment

- Render will clone your repository, build the application, and deploy it
- First deployment takes 5-10 minutes
- Watch the logs in real-time on the Render dashboard
- Look for "Started TrackingApplication" in the logs

## Step 5: Access Your Application

Once deployed, you'll get a URL like: `https://perishline-tracker.onrender.com`

- **Frontend Dashboard**: `https://your-app.onrender.com/`
- **API Base**: `https://your-app.onrender.com/api/`
- **Health Check**: `https://your-app.onrender.com/api/stores`

## Step 6: Initialize Sample Data

On first deployment, the application will automatically:
1. Create database tables
2. Load sample data (stores, products, inventory, sales history)

You can verify by visiting the dashboard URL.

## Alternative: Using render.yaml (Blueprint)

If you have the `render.yaml` file in your repository:

1. In Render dashboard, click "New +" → "Blueprint"
2. Connect your GitHub repository
3. Render will automatically detect `render.yaml` and configure everything
4. You'll still need to manually add the `DATABASE_URL` environment variable

## Troubleshooting

### Build Fails
- Check that Java 21 is specified in `pom.xml`
- Ensure Maven wrapper (`mvnw`) has execute permissions: `git update-index --chmod=+x mvnw`

### Database Connection Errors
- Verify `DATABASE_URL` is correctly set
- Ensure PostgreSQL dependency is in `pom.xml`
- Check database is in the same region as web service

### Application Won't Start
- Check logs in Render dashboard
- Verify `PORT` environment variable is not conflicting
- Ensure `server.port=${PORT:8080}` is in `application.properties`

### API Returns 404
- Check that the application has fully started (look for "Started TrackingApplication" in logs)
- Verify health check endpoint: `/api/stores`

## Free Tier Limitations

Render's free tier:
- ✅ 750 hours/month free compute
- ✅ Free PostgreSQL database (90 days, then deleted if inactive)
- ⚠️ App spins down after 15 minutes of inactivity (cold start ~30 seconds)
- ⚠️ 512 MB RAM limit

## Production Recommendations

For production use:
1. Upgrade to paid plan for always-on service
2. Set up custom domain
3. Enable auto-scaling
4. Set up monitoring and alerts
5. Configure automated backups
6. Use stronger passwords
7. Enable HTTPS (automatic on Render)
8. Set up environment-specific configurations

## Updating Your Application

After making changes:
```bash
git add .
git commit -m "Your commit message"
git push origin main
```

Render will automatically detect the push and redeploy (if auto-deploy is enabled).

## Monitoring

- **Logs**: View real-time logs in Render dashboard
- **Metrics**: Check CPU, memory, and request metrics
- **Alerts**: Set up email alerts for downtime

## Support

- Render Documentation: https://render.com/docs
- Render Community: https://community.render.com
- GitHub Issues: Report bugs in your repository

## Next Steps

1. Test all API endpoints
2. Verify data persistence across restarts
3. Set up monitoring and alerts
4. Configure custom domain (optional)
5. Share the dashboard URL with your team
