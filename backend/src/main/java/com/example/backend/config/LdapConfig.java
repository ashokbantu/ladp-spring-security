package com.example.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.ldap.LdapBindAuthenticationManagerFactory;
import org.springframework.security.ldap.DefaultSpringSecurityContextSource;
import org.springframework.security.ldap.userdetails.DefaultLdapAuthoritiesPopulator;

@Configuration
public class LdapConfig {

    @Bean
    public DefaultSpringSecurityContextSource contextSource(SecurityProperties properties) {
        String providerUrl = properties.ldap().url() + "/" + properties.ldap().baseDn();
        DefaultSpringSecurityContextSource contextSource = new DefaultSpringSecurityContextSource(providerUrl);
        contextSource.setUserDn(properties.ldap().managerDn());
        contextSource.setPassword(properties.ldap().managerPassword());
        return contextSource;
    }

    @Bean
    public AuthenticationManager ldapAuthenticationManager(DefaultSpringSecurityContextSource contextSource,
                                                           SecurityProperties properties) {
        LdapBindAuthenticationManagerFactory factory = new LdapBindAuthenticationManagerFactory(contextSource);
        if (properties.ldap().userDnPattern() != null && !properties.ldap().userDnPattern().isBlank()) {
            factory.setUserDnPatterns(properties.ldap().userDnPattern());
        }
        factory.setUserSearchBase(properties.ldap().userSearchBase());
        factory.setUserSearchFilter(properties.ldap().userSearchFilter());

        DefaultLdapAuthoritiesPopulator authoritiesPopulator =
                new DefaultLdapAuthoritiesPopulator(contextSource, properties.ldap().groupSearchBase());
        authoritiesPopulator.setGroupSearchFilter("(uniqueMember={0})");
        authoritiesPopulator.setConvertToUpperCase(true);
        authoritiesPopulator.setRolePrefix("ROLE_");

        factory.setLdapAuthoritiesPopulator(authoritiesPopulator);
        return factory.createAuthenticationManager();
    }
}
