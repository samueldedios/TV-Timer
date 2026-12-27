FROM python:3.13-slim
ENV PYTHONDONTWRITEBYTECODE=1 PYTHONUNBUFFERED=1
WORKDIR /srv
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt && useradd -u 10001 -M -s /usr/sbin/nologin tvtimer && install -d -o tvtimer -g tvtimer /datos
COPY tvtimer ./tvtimer
USER 10001
VOLUME /datos
EXPOSE 8088
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s CMD ["python","-c","import urllib.request as u;u.urlopen('http://127.0.0.1:8088/salud',timeout=2)"]
CMD ["uvicorn","tvtimer.api:app","--host","0.0.0.0","--port","8088","--no-server-header"]
