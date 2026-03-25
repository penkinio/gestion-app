FROM postgres:16-alpine

LABEL maintainer="gestion-app"
LABEL domain="approvisionnement"

ENV POSTGRES_DB=approvisionnement_db
ENV POSTGRES_USER=approvisionnement_user
ENV POSTGRES_PASSWORD=${POSTGRES_PASSWORD:-changeme_approvisionnement}
ENV PGDATA=/var/lib/postgresql/data/pgdata

COPY init.sql /docker-entrypoint-initdb.d/01-init.sql

#RUN echo "log_min_duration_statement = 500" >> /usr/share/postgresql/postgresql.conf.sample && \
#    echo "shared_preload_libraries = 'pg_stat_statements'" >> /usr/share/postgresql/postgresql.conf.sample

EXPOSE 5432

HEALTHCHECK --interval=10s --timeout=5s --retries=5 \
  CMD pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}
