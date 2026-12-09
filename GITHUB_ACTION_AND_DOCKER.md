# 🚀 Hướng dẫn Docker & GitHub Actions từ A đến Z

Tài liệu này cung cấp kiến thức toàn diện, dễ hiểu và thực chiến giúp bạn làm chủ **Docker** (đóng gói ứng dụng) và **GitHub Actions** (tự động hóa quy trình CI/CD).

---

## 📑 Mục lục
1. [Phần 1: Docker từ A đến Z](#phần-1-docker-từ-a-đến-z)
   - [1.1. Các khái niệm cốt lõi](#11-các-khái-niệm-cốt-lõi)
   - [1.2. Cách viết Dockerfile chuẩn](#12-cách-viết-dockerfile-chuẩn)
   - [1.3. Multi-stage Build (Tối ưu dung lượng Image)](#13-multi-stage-build-tối-ưu-dung-lượng-image)
   - [1.4. Sử dụng .dockerignore](#14-sử-dụng-dockerignore)
   - [1.5. Docker Compose (Chạy nhiều service)](#15-docker-compose-chạy-nhiều-service)
   - [1.6. Các lệnh Docker thường dùng](#16-các-lệnh-docker-thường-dùng)
2. [Phần 2: GitHub Actions từ A đến Z](#phần-2-github-actions-từ-a-đến-z)
   - [2.1. Các khái niệm cốt lõi](#21-các-khái-niệm-cốt-lõi)
   - [2.2. Cấu trúc file Workflow](#22-cấu-trúc-file-workflow)
   - [2.3. Quản lý Secrets (Bảo mật)](#23-quản-lý-secrets-bảo-mật)
3. [Phần 3: Kết hợp Docker + GitHub Actions (CI/CD hoàn chỉnh)](#phần-3-kết-hợp-docker--github-actions-cicd-hoàn-chỉnh)
   - [3.1. Luồng hoạt động (Pipeline)](#31-luồng-hoạt-động-pipeline)
   - [3.2. File Workflow hoàn chỉnh: Test -> Build -> Push -> Deploy](#32-file-workflow-hoàn-chỉnh-test---build---push---deploy)
4. [Phần 4: Best Practices (Kinh nghiệm thực chiến)](#phần-4-best-practices-kinh-nghiệm-thực-chiến)

---

## Phần 1: Docker từ A đến Z

### 1.1. Các khái niệm cốt lõi
Docker giúp đóng gói ứng dụng cùng toàn bộ môi trường (thư viện, cấu hình) vào một gói duy nhất để chạy giống hệt nhau trên mọi máy tính ("Chạy được trên máy tôi thì cũng chạy được trên server").

* **Dockerfile:** File văn bản chứa các câu lệnh hướng dẫn Docker cách đóng gói ứng dụng.
* **Docker Image:** Bản mẫu (chỉ đọc) được tạo ra từ `Dockerfile`. Giống như một *Class* trong lập trình hướng đối tượng.
* **Docker Container:** Một thực thể đang chạy được tạo ra từ *Image*. Giống như một *Object* được khởi tạo từ *Class*.
* **Docker Volume:** Nơi lưu trữ dữ liệu bền vững (ví dụ: dữ liệu Database) để không bị mất khi xóa Container.
* **Docker Network:** Mạng nội bộ giúp các Container giao tiếp được với nhau.

---

### 1.2. Cách viết `Dockerfile` chuẩn

Một `Dockerfile` cơ bản cho ứng dụng **Node.js** sẽ trông như sau:

```dockerfile
# 1. Chọn Base Image (nên dùng bản alpine để nhẹ nhất)
FROM node:20-alpine

# 2. Thiết lập thư mục làm việc bên trong container
WORKDIR /app

# 3. Copy file quản lý thư viện trước để tận dụng Docker Layer Cache
COPY package*.json ./

# 4. Cài đặt thư viện
RUN npm ci --only=production

# 5. Copy toàn bộ mã nguồn vào thư mục /app
COPY . .

# 6. Khai báo cổng mà ứng dụng sẽ lắng nghe (mang tính tài liệu)
EXPOSE 3000

# 7. Câu lệnh chạy ứng dụng khi container khởi động
CMD ["node", "index.js"]
```

**Giải thích các từ khóa quan trọng:**
* `FROM`: Luôn là dòng đầu tiên, chỉ định image gốc.
* `WORKDIR`: Tạo và di chuyển vào thư mục làm việc (tương đương `mkdir` + `cd`).
* `COPY <nguồn> <đích>`: Copy file từ máy host vào image.
* `RUN`: Chạy lệnh trong quá trình **build image** (ví dụ: cài đặt thư viện, biên dịch code).
* `ENV`: Thiết lập biến môi trường (VD: `ENV NODE_ENV=production`).
* `CMD`: Lệnh mặc định chạy khi **khởi động container**. Chỉ có 1 `CMD` có hiệu lực trong Dockerfile.

---

### 1.3. Multi-stage Build (Tối ưu dung lượng Image)

Khi dùng TypeScript, React, Go, hay Java, bạn cần môi trường để *build* code, nhưng khi *chạy* thật thì không cần công cụ build nữa. **Multi-stage Build** giúp image cuối cùng siêu nhẹ và bảo mật hơn.

```dockerfile
# --- GIAI ĐOẠN 1: BUILD ---
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

# --- GIAI ĐOẠN 2: PRODUCTION ---
FROM node:20-alpine AS runner
WORKDIR /app
ENV NODE_ENV=production

# Chỉ copy những thứ cần thiết từ giai đoạn 1 sang
COPY --from=builder /app/package*.json ./
RUN npm ci --only=production
COPY --from=builder /app/dist ./dist

# Chạy bằng user không có quyền root để bảo mật
USER node

EXPOSE 3000
CMD ["node", "dist/main.js"]
```

---

### 1.4. Sử dụng `.dockerignore`

Tạo file `.dockerignore` ở thư mục gốc (giống `.gitignore`) để tránh copy những file rác, file nặng hoặc file nhạy cảm vào Docker Image.

```text
node_modules
npm-debug.log
.git
.github
.env
dist
README.md
```

---

### 1.5. Docker Compose (Chạy nhiều service)

Khi ứng dụng cần chạy kèm Database (PostgreSQL, MongoDB) hoặc Redis, hãy dùng file `docker-compose.yml` để quản lý tất cả chỉ bằng 1 câu lệnh.

```yaml
services:
  # Service 1: Ứng dụng Backend
  app:
    build: .
    container_name: my_backend_app
    ports:
      - "3000:3000" # Cổng máy thật : Cổng container
    environment:
      - DATABASE_URL=postgres://user:password@db:5432/mydb
    depends_on:
      - db
    restart: unless-stopped

  # Service 2: Database PostgreSQL
  db:
    image: postgres:16-alpine
    container_name: my_postgres_db
    environment:
      POSTGRES_USER: user
      POSTGRES_PASSWORD: password
      POSTGRES_DB: mydb
    volumes:
      - postgres_data:/var/lib/postgresql/data # Lưu dữ liệu bền vững
    ports:
      - "5432:5432"

# Khai báo volume
volumes:
  postgres_data:
```

---

### 1.6. Các lệnh Docker thường dùng

```bash
# Build image từ Dockerfile ở thư mục hiện tại
docker build -t ten-ung-dung:1.0 .

# Chạy container từ image
docker run -d -p 3000:3000 --name my-app ten-ung-dung:1.0

# Xem các container đang chạy (-a để xem cả container đã tắt)
docker ps -a

# Xem log của container (-f để theo dõi realtime)
docker logs -f my-app

# Truy cập vào bên trong container để debug
docker exec -it my-app sh

# Chạy hệ thống bằng Docker Compose (chạy ngầm -d và build lại nếu có sửa code)
docker compose up -d --build

# Tắt và xóa các container của Docker Compose
docker compose down

# Dọn dẹp các image/container rác không dùng nữa
docker system prune -f
```

---

## Phần 2: GitHub Actions từ A đến Z

### 2.1. Các khái niệm cốt lõi
GitHub Actions là công cụ tích hợp sẵn trên GitHub giúp tự động hóa quy trình CI/CD (Kiểm thử, Build, Deploy).

* **Workflow:** Quy trình tự động hóa hoàn chỉnh, được định nghĩa bằng file YAML nằm trong thư mục `.github/workflows/`.
* **Event (Trigger):** Sự kiện kích hoạt Workflow (VD: `push` code lên nhánh `main`, tạo `pull_request`, hoặc chạy theo lịch `schedule`).
* **Job:** Một tập hợp các bước chạy trên cùng một máy ảo (Runner). Mặc định các Job chạy **song song**, có thể cấu hình chạy tuần tự bằng `needs`.
* **Step:** Từng bước nhỏ bên trong một Job (chạy lệnh shell hoặc gọi một Action có sẵn).
* **Action:** Các đoạn mã tái sử dụng được cộng đồng viết sẵn (VD: `actions/checkout@v4` để tải code về).
* **Runner:** Máy chủ ảo (Ubuntu, Windows, macOS) do GitHub cung cấp để thực thi Workflow.

---

### 2.2. Cấu trúc file Workflow

Tạo file `.github/workflows/ci.yml`:

```yaml
name: Continuous Integration (CI)

# 1. Khi nào workflow này chạy?
on:
  push:
    branches: [ "main", "develop" ]
  pull_request:
    branches: [ "main" ]

# 2. Các công việc cần làm
jobs:
  lint-and-test:
    runs-on: ubuntu-latest # Hệ điều hành của máy ảo

    steps:
      # Bước 1: Tải mã nguồn từ repo về máy ảo
      - name: Checkout code
        uses: actions/checkout@v4

      # Bước 2: Cài đặt Node.js và bật cache npm để chạy nhanh hơn
      - name: Setup Node.js
        uses: actions/setup-node@v4
        with:
          node-version: '20'
          cache: 'npm'

      # Bước 3: Cài đặt thư viện
      - name: Install dependencies
        run: npm ci

      # Bước 4: Kiểm tra lỗi cú pháp & chạy unit test
      - name: Run Linter & Tests
        run: |
          npm run lint
          npm test
```

---

### 2.3. Quản lý Secrets (Bảo mật)

Tuyệt đối **KHÔNG** viết mật khẩu, API Key, hoặc SSH Key trực tiếp vào file YAML. Hãy lưu chúng vào **GitHub Secrets**:

1. Vào Repository trên GitHub -> **Settings**.
2. Chọn **Secrets and variables** -> **Actions**.
3. Nhấn **New repository secret** để thêm các biến (VD: `DOCKER_USERNAME`, `DOCKER_PASSWORD`, `SSH_PRIVATE_KEY`).
4. Trong file YAML, gọi ra bằng cú pháp: `${{ secrets.TEN_BIEN }}`.

---

## Phần 3: Kết hợp Docker + GitHub Actions (CI/CD hoàn chỉnh)

### 3.1. Luồng hoạt động (Pipeline)

```text
[Dev Push Code lên nhánh main]
       │
       ▼
[Job 1: Test] ──> Chạy Unit Test & Lint (Nếu lỗi -> Dừng ngay)
       │ (Thành công)
       ▼
[Job 2: Build & Push] ──> Build Docker Image & Đẩy lên Docker Hub
       │ (Thành công)
       ▼
[Job 3: Deploy] ──> SSH vào Server -> Pull Image mới -> Khởi động lại Container
```

### 3.2. File Workflow hoàn chỉnh: Test -> Build -> Push -> Deploy

Tạo file `.github/workflows/cd.yml`:

```yaml
name: CI/CD Pipeline with Docker

on:
  push:
    branches: [ "main" ]

jobs:
  # ==========================================
  # JOB 1: KIỂM THỬ MÃ NGUỒN
  # ==========================================
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '20'
          cache: 'npm'
      - run: npm ci
      - run: npm test

  # ==========================================
  # JOB 2: BUILD & PUSH DOCKER IMAGE
  # ==========================================
  build-and-push:
    needs: test # Chỉ chạy khi Job 'test' thành công
    runs-on: ubuntu-latest
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3

      - name: Login to Docker Hub
        uses: docker/login-action@v3
        with:
          username: ${{ secrets.DOCKER_USERNAME }}
          password: ${{ secrets.DOCKER_PASSWORD }}

      - name: Build and push Docker image
        uses: docker/build-push-action@v6
        with:
          context: .
          push: true
          # Gắn tag 'latest' và tag theo mã commit (SHA) để dễ rollback
          tags: |
            ${{ secrets.DOCKER_USERNAME }}/my-app:latest
            ${{ secrets.DOCKER_USERNAME }}/my-app:${{ github.sha }}
          # Tận dụng cache của GitHub Actions để build siêu nhanh
          cache-from: type=gha
          cache-to: type=gha,mode=max

  # ==========================================
  # JOB 3: DEPLOY LÊN SERVER (VPS) QUA SSH
  # ==========================================
  deploy:
    needs: build-and-push # Chỉ chạy khi đã Push Image thành công
    runs-on: ubuntu-latest
    steps:
      - name: Deploy to VPS via SSH
        uses: appleboy/ssh-action@v1.0.3
        with:
          host: ${{ secrets.SERVER_HOST }}
          username: ${{ secrets.SERVER_USER }}
          key: ${{ secrets.SSH_PRIVATE_KEY }}
          script: |
            cd /path/to/your/project
            docker compose pull
            docker compose up -d --remove-orphans
            docker image prune -f
```

**Các Secrets cần cài đặt trên GitHub cho Workflow trên:**
* `DOCKER_USERNAME`: Tên tài khoản Docker Hub.
* `DOCKER_PASSWORD`: Access Token tạo từ Docker Hub (khuyên dùng Token thay vì mật khẩu chính).
* `SERVER_HOST`: Địa chỉ IP của VPS (VD: `103.xxx.xxx.xxx`).
* `SERVER_USER`: Tên user đăng nhập VPS (VD: `root` hoặc `ubuntu`).
* `SSH_PRIVATE_KEY`: Nội dung file private key SSH để đăng nhập không cần mật khẩu.

---

## Phần 4: Best Practices (Kinh nghiệm thực chiến)

### Đối với Docker:
1. **Dùng Image nhẹ:** Ưu tiên các tag `-alpine` hoặc `-slim` để giảm dung lượng từ vài trăm MB xuống vài chục MB.
2. **Tối ưu thứ tự lệnh trong Dockerfile:** Đặt những thứ ít thay đổi lên trên (`COPY package.json`, `RUN npm install`) và những thứ hay thay đổi xuống dưới (`COPY . .`) để tận dụng cơ chế Cache của Docker.
3. **Không chạy bằng quyền `root`:** Luôn thêm `USER node` (hoặc tạo user riêng) để tăng cường bảo mật nếu container bị tấn công.
4. **Cố định phiên bản Base Image:** Dùng `node:20.11-alpine` thay vì `node:latest` để tránh lỗi bất ngờ khi bản mới ra mắt.

### Đối với GitHub Actions:
1. **Dùng `concurrency` để hủy các lần chạy cũ:** Nếu bạn push liên tiếp 2 commit trong 10 giây, cấu hình này giúp hủy lần build cũ để tiết kiệm tài nguyên:
   ```yaml
   concurrency:
     group: ${{ github.workflow }}-${{ github.ref }}
     cancel-in-progress: true
   ```
2. **Luôn dùng phiên bản cố định cho Action:** Ví dụ `actions/checkout@v4` thay vì `@main`.
3. **Tận dụng Cache:** Luôn bật cache cho thư viện (`npm`, `pip`, `maven`) và Docker Buildx (`type=gha`) để giảm thời gian chạy CI/CD từ 5 phút xuống còn dưới 1 phút.