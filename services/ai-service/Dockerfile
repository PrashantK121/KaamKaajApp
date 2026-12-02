# syntax=docker/dockerfile:1
FROM python:3.12-slim
ENV PYTHONDONTWRITEBYTECODE=1 PYTHONUNBUFFERED=1
WORKDIR /app
COPY pyproject.toml .
COPY app ./app
RUN pip install --no-cache-dir . && useradd --system --uid 10001 app
USER 10001
EXPOSE 8000
# Runtime config mounted from ConfigMap; not baked into the image.
ENV KAAMKAAJ_CONFIG_FILE=/etc/kaamkaaj/config.yml
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
