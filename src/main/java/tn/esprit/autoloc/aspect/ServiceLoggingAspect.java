package tn.esprit.autoloc.aspect;

import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class ServiceLoggingAspect {

        // ----- Pointcuts -----
        @Pointcut("execution(* tn.esprit.autoloc.service.serviceImpl.*.*(..))")
        public void toutesLesMethodesService() {
        }

        @Pointcut("execution(* tn.esprit.autoloc.service.serviceImpl.*.create(..)) "
                        + "|| execution(* tn.esprit.autoloc.service.serviceImpl.*.update(..))")
        public void creationEtModification() {
        }

        @Pointcut("execution(* tn.esprit.autoloc.service.serviceImpl.*.deleteById(..))")
        public void suppression() {
        }

        @Pointcut("execution(* tn.esprit.autoloc.service.serviceImpl.*.affecter*(..)) "
                        + "|| execution(* tn.esprit.autoloc.service.serviceImpl.ReservationServiceImpl.creerReservationEtContratAssocie(..))")
        public void affectations() {
        }

        // ----- @Before : avant create / update -----
        @Before("creationEtModification()")
        public void avantEcriture(JoinPoint jp) {
                log.info("[BEFORE] {}.{}() appelée avec {}",
                                jp.getTarget().getClass().getSimpleName(),
                                jp.getSignature().getName(),
                                Arrays.toString(jp.getArgs()));
        }

        // ----- @AfterReturning : résultat des méthodes de lecture -----
        @AfterReturning(pointcut = "execution(* tn.esprit.autoloc.service.serviceImpl.*.find*(..))", returning = "resultat")
        public void apresLecture(JoinPoint jp, Object resultat) {
                log.info("[AFTER RETURNING] {}() a retourné : {}",
                                jp.getSignature().getName(), resultat);
        }

        // ----- @AfterThrowing : toute exception dans un service -----
        @AfterThrowing(pointcut = "toutesLesMethodesService()", throwing = "ex")
        public void apresException(JoinPoint jp, Throwable ex) {
                log.error("[AFTER THROWING] {}() a levé {} : {}",
                                jp.getSignature().getName(),
                                ex.getClass().getSimpleName(), ex.getMessage());
        }

        // ----- @After : après deleteById (succès ou échec) -----
        @After("suppression()")
        public void apresSuppression(JoinPoint jp) {
                log.info("[AFTER] suppression terminée dans {} avec args {}",
                                jp.getTarget().getClass().getSimpleName(),
                                Arrays.toString(jp.getArgs()));
        }

        // ----- @Around : durée des méthodes d'affectation -----
        @Around("affectations()")
        public Object mesurerDuree(ProceedingJoinPoint pjp) throws Throwable {
                long debut = System.currentTimeMillis();
                log.info("[AROUND - début] {}() args={}",
                                pjp.getSignature().getName(), Arrays.toString(pjp.getArgs()));
                try {
                        Object resultat = pjp.proceed();
                        log.info("[AROUND - fin] {}() OK en {} ms",
                                        pjp.getSignature().getName(), System.currentTimeMillis() - debut);
                        return resultat;
                } catch (Throwable t) {
                        log.warn("[AROUND - erreur] {}() a échoué après {} ms",
                                        pjp.getSignature().getName(), System.currentTimeMillis() - debut);
                        throw t;
                }
        }
}