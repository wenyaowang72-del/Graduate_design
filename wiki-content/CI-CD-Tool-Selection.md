# CI/CD Tool Selection

## Initial Choice: Jenkins

At the beginning of our project, we selected **Jenkins** as our CI/CD tool. The reasons for this choice included:

- **Private Repository Support**: Since our project is private, Jenkins allowed us to easily manage CI/CD pipelines without additional setup for authentication or permissions.
- **Cost-Free**: Jenkins is open-source and free to use, which aligned well with our limited budget.
- **Popularity and Community Support**: Jenkins has been widely adopted by developers around the world, making it easier to find tutorials, documentation, and community help.

However, as the project evolved and team collaboration became more central, some limitations emerged.

## Migration to GitHub Actions

Later, we decided to switch to **GitHub Actions** as our CI/CD platform. This change was driven by several key factors:

- **Organization-Level Benefits**: After migrating our project to a GitHub organization, we became eligible for free usage of GitHub Actions, removing the cost barrier entirely.
- **Collaboration Issues with Local Jenkins**: Our initial Jenkins instance was locally hosted, which made it difficult for multiple team members to access, monitor, and manage builds remotely.
- **AWS Hosting Constraints**: We attempted to move Jenkins to AWS for better accessibility, but the free tier provided by AWS was too limited to handle the resource demands of our CI/CD pipelines.

## Final Decision

After evaluating these challenges, GitHub Actions proved to be a more practical and scalable solution for our team:

- It integrates seamlessly with our GitHub repository.
- It supports collaborative development across team members.
- It remains free under our current setup.

## Conclusion

While Jenkins served us well at the beginning of our project, GitHub Actions ultimately provided a better fit for our workflow, collaboration needs, and budget constraints.
