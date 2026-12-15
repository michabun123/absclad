# sclad on AWS

| Resource | Name / value |
|---|---|
| Region | us-east-1 |
| ECR | `mnjlabs/sclad` |
| ECS | cluster `mnjlabs`, service `sclad`, task family `sclad` (Fargate 0.5 vCPU / 1 GB) |
| Load balancer | `mnjlabs-alb` — HTTPS rule (priority 16) host `sclad.mnjlabs.com` → target group `sclad-tg` (port 8080, health `/actuator/health/readiness`); HTTP rule redirects to HTTPS |
| Certificate | ACM `sclad.mnjlabs.com` (DNS validation, ISSUED, attached to the 443 listener as an SNI certificate) |
| AWS link | API Gateway HTTP API `ot6uhr719b` → **https://ot6uhr719b.execute-api.us-east-1.amazonaws.com**. Routes `ANY /` and `ANY /{proxy+}`, HTTP_PROXY integrations to the CloudFront URL, stage `$default` auto-deploy. Delete with `aws apigatewayv2 delete-api --api-id ot6uhr719b`. |
| HTTPS front door (works today) | CloudFront `E1I10WSWWQANMN` → **https://d2i99akyuwzndr.cloudfront.net**. Origin = ALB port 80 with a secret header `X-Sclad-Origin`; ALB HTTP rule **priority 2** forwards requests carrying that header to `sclad-tg`. Cache policy *CachingDisabled*, origin request policy *AllViewerExceptHostHeader* (cookies, CSRF header and `Accept-Language` reach the app). |
| Database | RDS `bearing-pg` (PostgreSQL 18, automatic backups 14 days, deletion protection on, Single-AZ), database `sclad`, user `sclad` — created by task `sclad-dbinit` (`dbinit-task.json`) |
| Secrets | `sclad/db-password`, `sclad/admin-password` (read by `ecsTaskExecutionRole` via inline policy `sclad-secrets-read`) |
| Logs | CloudWatch `/ecs/sclad` (30 days) |

## Custom domain (sclad.mnjlabs.com)

Live. DNS for `mnjlabs.com` is at Squarespace, with these 2 CNAME records (Host field without `.mnjlabs.com`; do not delete the second one, ACM renews with it):

| Host | Data |
|---|---|
| `sclad` | `mnjlabs-alb-1240948101.us-east-1.elb.amazonaws.com` |
| `_7e85a32101fcb4171d5160f669b0d39d.sclad` | `_b8ea168e14180a47d210cd4d59a0e29a.wzccmgtwzk.acm-validations.aws` |

The certificate was attached to the HTTPS listener with (only needed again for a new certificate):

```bash
MSYS_NO_PATHCONV=1 aws elbv2 add-listener-certificates   --listener-arn arn:aws:elasticloadbalancing:us-east-1:876762733422:listener/app/mnjlabs-alb/8b04ddde8fa53d12/5610aa0865cd0abd   --certificates CertificateArn=arn:aws:acm:us-east-1:876762733422:certificate/8108a696-c038-468e-8d17-a9eb2483a957
```

Troubleshooting the domain:
* `SEC_E_WRONG_PRINCIPAL` / wrong certificate right after attaching: the listener takes about a minute to serve a new SNI certificate.
* Site "not found" on one network but fine elsewhere: that resolver cached the old answer (Squarespace negative TTL 5 min, record TTL 4 h) — `ipconfig /flushdns`, or flush at https://developers.google.com/speed/public-dns/cache.
* Check what Squarespace itself serves: `nslookup -type=CNAME sclad.mnjlabs.com nsc1.squarespacedns.com`.

## E-mail from the server (optional)

The E-mail button works without this (phones attach the PDF through their own mail app; desktops download
the PDF and open the mail client). To send directly from the server with the PDF attached, add to the task
definition: `SPRING_MAIL_HOST` (e.g. `email-smtp.us-east-1.amazonaws.com`), `SPRING_MAIL_USERNAME`,
`SPRING_MAIL_PASSWORD` (as a secret) and `MAIL_FROM` (an SES-verified address).

## Release

```bash
deploy/aws/deploy.sh
```

## First admin password

```powershell
aws secretsmanager get-secret-value --secret-id sclad/admin-password --query SecretString --output text
```

Sign in as `admin`, then create the warehouse users under the account menu → Users. Change the admin
password there too; the secret is only used to create the first admin.

## Settings without a code change

Edit `environment` in `task-definition.json`, then run `deploy.sh`:
`COMPANY_NAME` (top of the printed form), `TALLY_ZONE`, `MAX_PHOTOS` (damage photos per report, default 30). Package types are no longer an env var: the admin manages them in the app (ניהול → סוגי אריזה), stored in the `package_type` table.

## Logs

```bash
MSYS_NO_PATHCONV=1 aws logs tail /ecs/sclad --follow
```

## E-mail (Amazon SES)

* Identity `sclad.mnjlabs.com` (Easy DKIM) — DNS records are listed in the main README ("Send by e-mail").
* Task role `sclad-task-role` (trust: `ecs-tasks.amazonaws.com`, this account only) with inline policy `ses-send-tally`:
  `ses:SendEmail` / `ses:SendRawEmail` on that identity, condition `ses:FromAddress = tally@sclad.mnjlabs.com`.
* Task env: `MAIL_TRANSPORT=ses`, `MAIL_SES_REGION=us-east-1`, `MAIL_FROM_NAME`, `MAIL_FROM` (empty = e-mail off).
* `task-definition.json` must stay ASCII (`\u` escapes for Hebrew) — the AWS CLI on Windows cannot read UTF-8 files.

