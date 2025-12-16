#!/bin/bash
echo $*

echo 'options single-request-reopen' >> /etc/resolv.conf

APP_TYPE=${APP_TYPE}
[ ! -z "$APP_TYPE" ] || { echo "APP_TYPE cannot be empty, please configure APP_TYPE, 0 for registry center, 1 for non-registry center application.";
        if [ "$1" = "stop" ]; then exit 0;
        else exit 1; fi; }

CLOUDSERVER_HOME=${APP_HOME}
[ -d "$CLOUDSERVER_HOME" ] || { echo "CLOUDSERVER_HOME path does not exist: $CLOUDSERVER_HOME";
        if [ "$1" = "stop" ]; then exit 0;
        else exit 1; fi; }

CONF_ENV=${CONF_ENV}
[ ! -z "$CONF_ENV" ] || { echo "Environment variable CONF_ENV is empty or configured incorrectly!";
                if [ "$1" = "stop" ]; then exit 0;
        else exit 1; fi; }

LOG_LEVEL=${LOG_LEVEL}
[ ! -z "$LOG_LEVEL" ] || { echo "Environment variable LOG_LEVEL is empty or configured incorrectly!";
               if [ "$1" = "stop" ]; then exit 0;
        else exit 1; fi; }

POD_NAME=${POD_NAME}
[ ! -z "$POD_NAME" ] || { echo "Environment variable POD_NAME is empty or configured incorrectly!";
               if [ "$1" = "stop" ]; then exit 0;
        else exit 1; fi; }

APP_CONFIG=${APP_CONFIG}
[ ! -z "$APP_CONFIG" ] || { echo " APP_CONFIG is empty or configured incorrectly!${APP_CONFIG}";
               if [ "$1" = "stop" ]; then exit 0;
        else exit 1; fi; }

SERVICE_HOME=${SERVICE_HOME}
[ ! -z "$SERVICE_HOME" ] || { echo "SERVICE_HOME file does not exist or no permission: $SERVICE_HOME";
        if [ "$1" = "stop" ]; then exit 0;
        else exit 5; fi; }

NAME=${APPNAME}
export NAME
[ ! -z "$NAME" ] || { echo "Environment variable APPNAME is empty or configured incorrectly!";
        if [ "$1" = "stop" ]; then exit 0;
       else exit 5; fi; }

PORT=${SERVER_PORT}

[ ! -z "$PORT" ] || { echo "Environment variable SPRING_APPLICATION_PORT is empty or configured incorrectly!";
       if [ "$1" = "stop" ]; then exit 0;
       else exit 5; fi; }

NAME_UPPER="$(echo $NAME| tr '[:lower:]' '[:upper:]')" 

HOSTNAME=`hostname`

[ ! -z "$HOSTNAME" ] || { echo "hostname configuration error, please check /etc/hosts file configuration.";
        if [ "$1" = "stop" ]; then exit 0;
        else exit 5; fi; }


CLOUDSERVER_PID_FILE="$CLOUDSERVER_HOME/pid" 

CLOUDSERVER_JAVA_CMD="$JAVA_HOME/bin/java" 

GC_LOG_PATH="$CLOUDSERVER_HOME/logs/$NAME/$POD_NAME"
{ ls $GC_LOG_PATH &>/dev/null || { echo "Pod subdirectory does not exist, starting to create...";mkdir -p $GC_LOG_PATH && echo "Pod subdirectory created successfully!" || exit 1; };  }

JAVA_OPTIONS="${APP_PARAM} -Xloggc:$GC_LOG_PATH/gc.log "

APP_JAR_NAME=`ls $SERVICE_HOME/lib/*.jar | awk -F'[/]+' {'print $NF'}`
[ ! -z "$APP_JAR_NAME" ] || { echo "APP_JAR_NAME is empty or configured incorrectly!";
                if [ "$1" = "stop" ]; then exit 0;
        else exit 5; fi; }

PINPOINT_ENABLE=${PINPOINT_ENABLE}
PINPOINT_OPTIONS_VER=${PINPOINT_OPTIONS_VER}
PINPOINT_OPTIONS=""
if [[ $PINPOINT_ENABLE == 'true' ]] ; then
    SPEED_ENV=${SPEED_ENV}
    [ ! -z "$SPEED_ENV" ] || { echo "PINPOINT is already enabled, but SPEED_ENV is not configured";
        if [ "$1" = "stop" ]; then exit 0;
        else exit 5; fi; }
    echo "Enable Pinpoint"
    AGENT_ID=`echo -n $POD_NAME|openssl dgst -md5 -binary|base64|sed "s/+/-/g;s/\//_/g;s/=//g"`
    if [[ "${PINPOINT_OPTIONS_VER}" == "new" ]] ; then
        PINPOINT_OPTIONS=" -javaagent:/opt/springcloud/data/pinpoint-1.8.4/pinpoint-bootstrap-1.8.4.jar -Dpinpoint.agentId=$AGENT_ID -Dpinpoint.applicationName=$NAME-$SPEED_ENV "
    else
        PINPOINT_OPTIONS=" -javaagent:/opt/springcloud/data/pinpoint/pinpoint-bootstrap-1.8.4.jar -Dpinpoint.agentId=$AGENT_ID -Dpinpoint.applicationName=$NAME-$SPEED_ENV "
    fi
else
    echo "Pinpoint not enabled"
fi

if [[ $RPC_MODE == 'ISTIO_ETCD' ]] ; then
    TTL_AGENT="-javaagent:/opt/springcloud/data/ttl-agent/transmittable-thread-local-2.11.5.jar"
fi

#Rasp
RASP_OPTIONS=""
if [[ $RASP_ENABLE == 'true' ]] ; then
    tar -zxf /opt/springcloud/data/OpenRasp/rasp-java.tar.gz -C /tmp \
    && mv /tmp/rasp-*/rasp /rasp \
    && echo "cloud.enable: true" >> /rasp/conf/openrasp.yml \
    && echo "cloud.backend_url: ${RASP_BACKEND_URL}" >> /rasp/conf/openrasp.yml \
    && echo "cloud.app_id: ${RASP_APP_ID}" >> /rasp/conf/openrasp.yml \
    && echo "cloud.app_secret: ${RASP_APP_SECRET}" >> /rasp/conf/openrasp.yml \
    && RASP_OPTIONS="-javaagent:/rasp/rasp.jar"
else
    echo "Rasp not enabled"
fi

MAIN_CLASS=${MAIN_CLASS}

DEPEND_COMMON=${DEPEND_COMMON}

SPEED_ENV=${SPEED_ENV}
[ ! -z "$SPEED_ENV" ] || { echo "Environment variable SPEED_ENV is empty or configured incorrectly!";
        if [ "$1" = "stop" ]; then exit 0;
        else exit 1; fi; }

echo $MAIN_CLASS

JAVA_CMD="$CLOUDSERVER_JAVA_CMD $TTL_AGENT $JAVA_OPTIONS $PINPOINT_OPTIONS $RASP_OPTIONS -Dspeed.env=$SPEED_ENV -DjarPath=$SERVICE_HOME/lib/$APP_JAR_NAME -Xbootclasspath/a:$SERVICE_HOME/config/$CONF_ENV  -jar $SERVICE_HOME/lib/$APP_JAR_NAME "
#JAVA_CMD="$CLOUDSERVER_JAVA_CMD $JAVA_OPTIONS $PINPOINT_OPTIONS $RASP_OPTIONS -Dspeed.env=$SPEED_ENV -DjarPath=$SERVICE_HOME/lib/$APP_JAR_NAME -jar $SERVICE_HOME/lib/$APP_JAR_NAME "

PARAMS=" --server.tomcat.max-threads=1000"

RETVAL=0

#Check if port is being listened to
function checkport(){
    PID=$1
    num=`netstat -ntpl | grep $PID/ | wc -l`
    print_comm="netstat -ntpl 2>&1 | grep $PID/ " 
    echo "Checking port listening status, please wait!"
    while [[ $num -le 0 ]];
    do
        echo -ne "."
        sleep 1
        num=`netstat -ntpl | grep $PID/ | wc -l`
        if [ $num -gt 0 ];then
            echo ""
            echo "Port listening information is as follows:"
            printline= eval "$print_comm"
            echo $printline
        fi
    done

}

#Query registry center status
function getstatus() {
  APPSTATUS=`curl -XGET ${URL}apps -s | egrep '<instanceId>|<status>' |sed '1,$s/\s\+<instanceId>\|\s\+<status>\|<\/status>//g' |sed 'N;s/<\/instanceId>\n/ /g' | grep ${APPNAME} |awk {'print $2'}`
  echo ${APPSTATUS}
}

#Start service method
function start() {
    START_COMM="$JAVA_CMD $PARAMS &"
    echo "Execute start command:[$START_COMM]"
    eval "$START_COMM" 
    RETVAL=$?
    if [ $RETVAL = 0 ]; then
        PID=$!
        echo $PID > "$CLOUDSERVER_PID_FILE" 
        echo "Start command executed successfully!"
        wait $PID
    else
        echo "failure" 
    fi
}

#Stop service method
function stop() {
    if [ $APP_TYPE != 0 ]; then
        sleep 5
        cd /opt/SpringCloud/logs/${NAME}/  &&  mv ${POD_NAME} ${POD_NAME}_$(date +%Y%m%d)
    fi
    kill `cat "$CLOUDSERVER_PID_FILE"`
    sleep 5
    kill -9 `cat "$CLOUDSERVER_PID_FILE"`
}

case $1 in
    start)
        start
        ;;
    stop)
        stop
        ;;
    restart)
        stop
        start
        ;;        
    *)
        echo "Usage: $0 {start|stop|status|try-restart|restart|force-reload|reload|probe}" 
        exit 1
        ;;

esac

exit $RETVAL
