#
# Copyright (c) 2009-2023. Authors: see NOTICE file.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

ARG CYTOMINE_CORE_URL=https://github.com/Cytomine-ULiege/Cytomine-core/releases/download
ARG CYTOMINE_CORE_VERSION
ARG LOGROTATE_URL=https://github.com/logrotate/logrotate/releases/download
ARG LOGROTATE_VERSION=3.18.0
ARG UBUNTU_VERSION=22.04

#######################################################################################
# Stage: download dependencies

FROM ubuntu:${UBUNTU_VERSION} as deps-downloader

ARG LOGROTATE_URL
ARG LOGROTATE_VERSION

RUN apt-get update -y && apt-get -y install \
      autoconf \
      automake \
      build-essential \
      libpopt-dev \
      libtool \
      logrotate \
      make \
      wget \
      xz-utils

RUN sed -i "/su root syslog/c\su root root" /etc/logrotate.conf
ENV LANG C.UTF-8
ENV DEBIAN_FRONTEND noninteractive

RUN cd /tmp/ && wget ${LOGROTATE_URL}/${LOGROTATE_VERSION}/logrotate-${LOGROTATE_VERSION}.tar.xz && tar -xJf logrotate-${LOGROTATE_VERSION}.tar.xz
RUN cd /tmp/logrotate-${LOGROTATE_VERSION} && autoreconf -fiv && ./configure && make
RUN cp /tmp/logrotate-${LOGROTATE_VERSION}/logrotate /usr/sbin/logrotate

#######################################################################################
# Stage: Cytomine core image

FROM tomcat:9.0-jdk8-openjdk-slim-bullseye AS production

ARG CYTOMINE_CORE_URL
ARG CYTOMINE_CORE_VERSION
ARG LOGROTATE_VERSION

# base librairies and configuration
RUN apt-get update -y && apt-get -y install \
      logrotate \
      wget

RUN sed -i "/su root syslog/c\su root root" /etc/logrotate.conf
ENV LANG C.UTF-8
ENV DEBIAN_FRONTEND noninteractive

COPY --from=deps-downloader --chmod=774 /tmp/logrotate-${LOGROTATE_VERSION}/logrotate /usr/sbin/logrotate

# core specificities

RUN ln -s /usr/local/tomcat /var/lib/tomcat9 #for backward compatibility
RUN ln -s /usr/share/tomcat9/.grails /root/.grails #for backward compatibility

RUN rm -rf /var/lib/tomcat9/webapps/* \
      && cd /var/lib/tomcat9/webapps/ \
      && wget ${CYTOMINE_CORE_URL}/${CYTOMINE_CORE_VERSION}/cytomine-core-${CYTOMINE_CORE_VERSION}.war -O ROOT.war
RUN cd /var/lib/tomcat9/ \
      && wget ${CYTOMINE_CORE_URL}/${CYTOMINE_CORE_VERSION}/restapidoc.json -O restapidoc.json

RUN mkdir -p /usr/share/tomcat9/.grails

RUN touch /tmp/addHosts.sh
ADD setenv.sh /tmp/setenv.sh
RUN chmod +x /tmp/setenv.sh
ADD deploy.sh /tmp/deploy.sh
RUN chmod +x /tmp/deploy.sh

ENTRYPOINT ["/tmp/deploy.sh"]
