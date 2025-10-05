# 🏗️ AWS Infrastructure as Code (IaC) — Multi-Environment Setup (Java 21)

This repository defines a modular and configurable **AWS Infrastructure as Code (IaC)** solution using **Java 21**.  
It provisions all essential AWS resources for running microservices — including **networking, compute, storage, databases, secrets, and UI hosting** — and supports **multiple environments** (`dev`, `staging`, `prod`).

---

## 🚀 Overview

This project enables reproducible and scalable AWS environments using **code-defined infrastructure stacks**.  
Each stack is independently deployable and configurable, allowing teams to manage and evolve their infrastructure safely.

---

## 🧱 Core Infrastructure Stacks

| Stack | Description |
|-------|--------------|
| **NetworkingStack** | Creates the base network topology (VPC, subnets, NAT gateways, route tables, Internet Gateway). |
| **DatabaseStack** | Provisions RDS (PostgreSQL/MySQL) or DynamoDB tables. Supports automatic backups and encryption. |
| **ComputeStack** | Defines compute layer — ECS Fargate clusters, EKS nodes, or Lambda functions for microservices. |
| **MicroserviceStack** | Deploys microservices packaged as Docker containers or Spring Boot JARs, linked with ALB & CloudWatch. |
| **StorageStack** | Creates S3 buckets for data storage, static assets, and backups with lifecycle rules. |
| **UIHostingStack** | Deploys front-end (Angular/React) to S3 + CloudFront with HTTPS via ACM. |
| **SecretsStack** | Manages secrets and credentials in AWS Secrets Manager or SSM Parameter Store. |
| **MonitoringStack** | Adds CloudWatch dashboards, alarms, and optional Prometheus/Grafana integration. |

---

## 🌍 Environment Support

The setup supports **multiple environments** using configuration profiles:

## Useful commands

 * `mvn package`     compile and run tests
 * `cdk ls`          list all stacks in the app
 * `cdk synth`       emits the synthesized CloudFormation template
 * `cdk deploy`      deploy this stack to your default AWS account/region
 * `cdk diff`        compare deployed stack with current state
 * `cdk docs`        open CDK documentation

Enjoy!
